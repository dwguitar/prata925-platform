package com.prata925.application.service;

import com.prata925.domain.exception.BadRequestException;
import com.prata925.domain.exception.NotFoundException;
import com.prata925.domain.model.Address;
import com.prata925.domain.model.CartRecord;
import com.prata925.domain.model.OrderRecord;
import com.prata925.domain.model.OrderStatus;
import com.prata925.domain.model.PaymentRecord;
import com.prata925.domain.port.out.CartRepositoryPort;
import com.prata925.domain.port.out.CustomerRepositoryPort;
import com.prata925.domain.port.out.MercadoPagoPort;
import com.prata925.domain.port.out.OrderRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.CreateOrderRequest;
import com.prata925.infrastructure.adapter.in.web.dto.OrderDetail;
import com.prata925.infrastructure.adapter.in.web.dto.PaymentInitRequest;
import com.prata925.infrastructure.adapter.in.web.dto.PaymentInitResponse;
import com.prata925.infrastructure.adapter.in.web.dto.PaymentStatusResponse;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteRequest;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteResponse;
import io.micrometer.core.instrument.Counter;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    private final CartRepositoryPort cartRepository;
    private final CustomerRepositoryPort customerRepository;
    private final OrderRepositoryPort orderRepository;
    private final ShippingService shippingService;
    private final MercadoPagoPort mercadoPagoPort;
    private final Counter ordersCreatedCounter;

    public CheckoutService(
            CartRepositoryPort cartRepository,
            CustomerRepositoryPort customerRepository,
            OrderRepositoryPort orderRepository,
            ShippingService shippingService,
            MercadoPagoPort mercadoPagoPort,
            Counter ordersCreatedCounter) {
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.shippingService = shippingService;
        this.mercadoPagoPort = mercadoPagoPort;
        this.ordersCreatedCounter = ordersCreatedCounter;
    }

    public ShippingQuoteResponse quoteShipping(ShippingQuoteRequest request) {
        return shippingService.quote(request);
    }

    @Transactional
    public OrderDetail createOrder(UUID customerId, CreateOrderRequest request, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = orderRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return DtoMapper.toOrderDetail(existing.get());
            }
        }
        CartRecord cart = cartRepository
                .findById(request.getCartId())
                .orElseThrow(() -> new NotFoundException("Carrinho não encontrado"));
        if (cart.items().isEmpty()) {
            throw new BadRequestException("Carrinho vazio");
        }
        Address address = customerRepository.findAddressesByCustomerId(customerId).stream()
                .filter(a -> a.id().equals(request.getAddressId()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Endereço não encontrado"));
        long subtotal = cart.items().stream()
                .mapToLong(i -> i.unitPriceCents() * i.quantity())
                .sum();
        var shippingOption = shippingService.resolveByCode(address.zipCode(), address.state(), request.getShippingCode());
        long total = subtotal + shippingOption.priceCents();
        List<OrderRepositoryPort.OrderItemInput> items = cart.items().stream()
                .map(i -> new OrderRepositoryPort.OrderItemInput(
                        i.productId(), i.variantId(), i.productName(), i.quantity(), i.unitPriceCents()))
                .toList();
        OrderRecord order = orderRepository.createOrder(
                customerId,
                cart.id(),
                address.id(),
                OrderStatus.AWAITING_PAYMENT,
                subtotal,
                shippingOption.priceCents(),
                total,
                request.getShippingCode(),
                idempotencyKey,
                items);
        cartRepository.clearCart(cart.id());
        ordersCreatedCounter.increment();
        return DtoMapper.toOrderDetail(order);
    }

    public PaymentInitResponse initiatePayment(UUID customerId, UUID orderId, PaymentInitRequest request) {
        OrderRecord order = orderRepository
                .findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
        if (!order.customerId().equals(customerId)) {
            throw new BadRequestException("Pedido não pertence ao cliente");
        }
        MercadoPagoPort.PaymentResult result =
                switch (request.getMethod()) {
                    case PIX -> mercadoPagoPort.createPixPayment(orderId, order.totalCents(), "Pedido " + orderId);
                    case CARD -> mercadoPagoPort.createCardPayment(orderId, order.totalCents(), request.getCardToken());
                    case BOLETO -> mercadoPagoPort.createBoletoPayment(orderId, order.totalCents(), "Pedido " + orderId);
                };
        PaymentRecord payment = new PaymentRecord(
                UUID.randomUUID(),
                orderId,
                request.getMethod().getValue(),
                result.externalId(),
                result.status(),
                order.totalCents(),
                result.pixQrCode(),
                result.pixCopyPaste(),
                result.boletoBarcode(),
                result.boletoTicketUrl(),
                result.boletoDueDate(),
                java.time.Instant.now(),
                java.time.Instant.now());
        orderRepository.createPayment(payment);
        PaymentInitResponse response = new PaymentInitResponse();
        response.setPaymentId(payment.id());
        response.setMethod(request.getMethod().getValue());
        response.setPixQrCode(result.pixQrCode());
        response.setPixCopyPaste(result.pixCopyPaste());
        response.setBoletoBarcode(result.boletoBarcode());
        response.setBoletoTicketUrl(result.boletoTicketUrl());
        response.setBoletoDueDate(
                result.boletoDueDate() != null ? java.time.LocalDate.parse(result.boletoDueDate()) : null);
        response.setStatus(result.status());
        return response;
    }

    public PaymentStatusResponse getPaymentStatus(UUID customerId, UUID orderId) {
        OrderRecord order = orderRepository
                .findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
        if (!order.customerId().equals(customerId)) {
            throw new BadRequestException("Pedido não pertence ao cliente");
        }
        PaymentStatusResponse response = new PaymentStatusResponse();
        response.setOrderId(orderId);
        response.setStatus(order.status().name());
        if (order.paidAt() != null) {
            response.setPaidAt(order.paidAt().atOffset(java.time.ZoneOffset.UTC));
        }
        return response;
    }
}
