package com.prata925.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.prata925.domain.exception.BadRequestException;
import com.prata925.domain.exception.NotFoundException;
import com.prata925.domain.model.Address;
import com.prata925.domain.model.CartItemRecord;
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
import com.prata925.infrastructure.config.AppProperties;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private CartRepositoryPort cartRepository;

    @Mock
    private CustomerRepositoryPort customerRepository;

    @Mock
    private OrderRepositoryPort orderRepository;

    @Mock
    private MercadoPagoPort mercadoPagoPort;

    private CheckoutService checkoutService;
    private ShippingService shippingService;

    private final UUID customerId = UUID.randomUUID();
    private final UUID cartId = UUID.randomUUID();
    private final UUID addressId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final UUID variantId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        shippingService = new ShippingService(
                new AppProperties(null, null, null, new AppProperties.Shipping("50,51,52,53,54"), null, null, null, null, null));
        checkoutService = new CheckoutService(
                cartRepository,
                customerRepository,
                orderRepository,
                shippingService,
                mercadoPagoPort,
                new SimpleMeterRegistry().counter("orders.created"));
    }

    @Test
    void createOrderBuildsOrderAndClearsCart() {
        CartItemRecord item = new CartItemRecord(
                UUID.randomUUID(), productId, "Anel Prata", variantId, 2, 5000L, "img.jpg");
        CartRecord cart = new CartRecord(cartId, customerId, null, List.of(item));
        Address address = sampleAddress();
        UUID orderId = UUID.randomUUID();
        OrderRecord created = new OrderRecord(
                orderId,
                customerId,
                cartId,
                addressId,
                OrderStatus.AWAITING_PAYMENT,
                10000L,
                1500L,
                11500L,
                "RMR_MOTOBOY",
                null,
                Instant.now(),
                null,
                List.of(),
                List.of());

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));
        when(customerRepository.findAddressesByCustomerId(customerId)).thenReturn(List.of(address));
        when(orderRepository.createOrder(
                        eq(customerId),
                        eq(cartId),
                        eq(addressId),
                        eq(OrderStatus.AWAITING_PAYMENT),
                        eq(10000L),
                        eq(1500L),
                        eq(11500L),
                        eq("RMR_MOTOBOY"),
                        eq(null),
                        anyList()))
                .thenReturn(created);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCartId(cartId);
        request.setAddressId(addressId);
        request.setShippingCode("RMR_MOTOBOY");

        OrderDetail detail = checkoutService.createOrder(customerId, request, null);

        assertThat(detail.getOrderId()).isEqualTo(orderId);
        assertThat(detail.getSubtotalCents()).isEqualTo(10000L);
        assertThat(detail.getShippingCents()).isEqualTo(1500L);
        assertThat(detail.getTotalCents()).isEqualTo(11500L);
        verify(cartRepository).clearCart(cartId);
    }

    @Test
    void createOrderRejectsEmptyCart() {
        CartRecord cart = new CartRecord(cartId, customerId, null, List.of());
        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCartId(cartId);
        request.setAddressId(addressId);
        request.setShippingCode("RMR_MOTOBOY");

        assertThatThrownBy(() -> checkoutService.createOrder(customerId, request, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Carrinho vazio");
        verify(orderRepository, never()).createOrder(any(), any(), any(), any(), anyLong(), anyLong(), anyLong(), any(), any(), anyList());
    }

    @Test
    void createOrderRejectsMissingCart() {
        when(cartRepository.findById(cartId)).thenReturn(Optional.empty());

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCartId(cartId);
        request.setAddressId(addressId);
        request.setShippingCode("RMR_MOTOBOY");

        assertThatThrownBy(() -> checkoutService.createOrder(customerId, request, null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Carrinho não encontrado");
    }

    @Test
    void createOrderRejectsUnknownAddress() {
        CartItemRecord item = new CartItemRecord(
                UUID.randomUUID(), productId, "Anel Prata", variantId, 1, 5000L, "img.jpg");
        when(cartRepository.findById(cartId))
                .thenReturn(Optional.of(new CartRecord(cartId, customerId, null, List.of(item))));
        when(customerRepository.findAddressesByCustomerId(customerId)).thenReturn(List.of());

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCartId(cartId);
        request.setAddressId(addressId);
        request.setShippingCode("RMR_MOTOBOY");

        assertThatThrownBy(() -> checkoutService.createOrder(customerId, request, null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Endereço não encontrado");
    }

    @Test
    void createOrderReturnsExistingWhenIdempotencyKeyMatches() {
        UUID orderId = UUID.randomUUID();
        OrderRecord existing = new OrderRecord(
                orderId,
                customerId,
                cartId,
                addressId,
                OrderStatus.AWAITING_PAYMENT,
                5000L,
                1500L,
                6500L,
                "RMR_MOTOBOY",
                null,
                Instant.now(),
                null,
                List.of(),
                List.of());

        when(orderRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCartId(cartId);
        request.setAddressId(addressId);
        request.setShippingCode("RMR_MOTOBOY");

        OrderDetail detail = checkoutService.createOrder(customerId, request, "idem-1");

        assertThat(detail.getOrderId()).isEqualTo(orderId);
        verify(cartRepository, never()).findById(any());
        verify(orderRepository, never()).createOrder(any(), any(), any(), any(), anyLong(), anyLong(), anyLong(), any(), any(), anyList());
    }

    @Test
    void initiatePixPaymentCreatesPaymentRecord() {
        UUID orderId = UUID.randomUUID();
        OrderRecord order = awaitingPaymentOrder(orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(mercadoPagoPort.createPixPayment(orderId, 6500L, "Pedido " + orderId))
                .thenReturn(new MercadoPagoPort.PaymentResult("ext-pix", "pending", "qr", "copy", null, null, null));

        PaymentInitRequest request = new PaymentInitRequest();
        request.setMethod(PaymentInitRequest.MethodEnum.PIX);

        PaymentInitResponse response = checkoutService.initiatePayment(customerId, orderId, request);

        assertThat(response.getMethod()).isEqualTo("PIX");
        assertThat(response.getStatus()).isEqualTo("pending");
        assertThat(response.getPixQrCode()).isEqualTo("qr");
        assertThat(response.getPixCopyPaste()).isEqualTo("copy");
        verify(mercadoPagoPort).createPixPayment(orderId, 6500L, "Pedido " + orderId);
        verify(orderRepository).createPayment(any(PaymentRecord.class));
    }

    @Test
    void initiateCardPaymentCreatesPaymentRecord() {
        UUID orderId = UUID.randomUUID();
        OrderRecord order = awaitingPaymentOrder(orderId);
        String cardToken = "tok_test_abc123";

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(mercadoPagoPort.createCardPayment(orderId, 6500L, cardToken))
                .thenReturn(new MercadoPagoPort.PaymentResult("ext-card", "approved", null, null, null, null, null));

        PaymentInitRequest request = new PaymentInitRequest();
        request.setMethod(PaymentInitRequest.MethodEnum.CARD);
        request.setCardToken(cardToken);

        PaymentInitResponse response = checkoutService.initiatePayment(customerId, orderId, request);

        assertThat(response.getMethod()).isEqualTo("CARD");
        assertThat(response.getStatus()).isEqualTo("approved");
        assertThat(response.getPixQrCode()).isNull();
        assertThat(response.getPixCopyPaste()).isNull();
        verify(mercadoPagoPort).createCardPayment(orderId, 6500L, cardToken);
        verify(mercadoPagoPort, never()).createPixPayment(any(), anyLong(), any());
        verify(mercadoPagoPort, never()).createBoletoPayment(any(), anyLong(), any());
        verify(orderRepository).createPayment(any(PaymentRecord.class));
    }

    @Test
    void initiateBoletoPaymentCreatesPaymentRecord() {
        UUID orderId = UUID.randomUUID();
        OrderRecord order = awaitingPaymentOrder(orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(mercadoPagoPort.createBoletoPayment(orderId, 6500L, "Pedido " + orderId))
                .thenReturn(new MercadoPagoPort.PaymentResult(
                        "ext-boleto",
                        "pending",
                        null,
                        null,
                        "23793.38128 60000.000003 00000.000400 1 84340000006500",
                        "https://mpago.la/boleto",
                        "2026-07-01"));

        PaymentInitRequest request = new PaymentInitRequest();
        request.setMethod(PaymentInitRequest.MethodEnum.BOLETO);

        PaymentInitResponse response = checkoutService.initiatePayment(customerId, orderId, request);

        assertThat(response.getMethod()).isEqualTo("BOLETO");
        assertThat(response.getStatus()).isEqualTo("pending");
        assertThat(response.getBoletoBarcode()).isEqualTo("23793.38128 60000.000003 00000.000400 1 84340000006500");
        assertThat(response.getBoletoTicketUrl()).isEqualTo("https://mpago.la/boleto");
        assertThat(response.getBoletoDueDate()).hasToString("2026-07-01");
        assertThat(response.getPixQrCode()).isNull();
        verify(mercadoPagoPort).createBoletoPayment(orderId, 6500L, "Pedido " + orderId);
        verify(mercadoPagoPort, never()).createPixPayment(any(), anyLong(), any());
        verify(mercadoPagoPort, never()).createCardPayment(any(), anyLong(), any());
        verify(orderRepository).createPayment(any(PaymentRecord.class));
    }

    @Test
    void initiatePaymentRejectsForeignOrder() {
        UUID orderId = UUID.randomUUID();
        OrderRecord order = new OrderRecord(
                orderId,
                UUID.randomUUID(),
                cartId,
                addressId,
                OrderStatus.AWAITING_PAYMENT,
                5000L,
                1500L,
                6500L,
                "RMR_MOTOBOY",
                null,
                Instant.now(),
                null,
                List.of(),
                List.of());

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        PaymentInitRequest request = new PaymentInitRequest();
        request.setMethod(PaymentInitRequest.MethodEnum.PIX);

        assertThatThrownBy(() -> checkoutService.initiatePayment(customerId, orderId, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Pedido não pertence ao cliente");
    }

    @Test
    void getPaymentStatusReturnsOrderState() {
        UUID orderId = UUID.randomUUID();
        Instant paidAt = Instant.parse("2026-01-15T10:00:00Z");
        OrderRecord order = new OrderRecord(
                orderId,
                customerId,
                cartId,
                addressId,
                OrderStatus.PAID,
                5000L,
                1500L,
                6500L,
                "RMR_MOTOBOY",
                null,
                Instant.now(),
                paidAt,
                List.of(),
                List.of());

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        PaymentStatusResponse response = checkoutService.getPaymentStatus(customerId, orderId);

        assertThat(response.getOrderId()).isEqualTo(orderId);
        assertThat(response.getStatus()).isEqualTo("PAID");
        assertThat(response.getPaidAt()).isNotNull();
    }

    private Address sampleAddress() {
        return new Address(
                addressId,
                customerId,
                "Casa",
                "Rua A",
                "100",
                null,
                "Boa Viagem",
                "Recife",
                "PE",
                "51000-000");
    }

    private OrderRecord awaitingPaymentOrder(UUID orderId) {
        return new OrderRecord(
                orderId,
                customerId,
                cartId,
                addressId,
                OrderStatus.AWAITING_PAYMENT,
                5000L,
                1500L,
                6500L,
                "RMR_MOTOBOY",
                null,
                Instant.now(),
                null,
                List.of(),
                List.of());
    }
}
