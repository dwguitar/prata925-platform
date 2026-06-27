package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.CheckoutService;
import com.prata925.infrastructure.adapter.in.web.api.CheckoutApi;
import com.prata925.infrastructure.adapter.in.web.dto.CreateOrderRequest;
import com.prata925.infrastructure.adapter.in.web.dto.OrderDetail;
import com.prata925.infrastructure.adapter.in.web.dto.PaymentInitRequest;
import com.prata925.infrastructure.adapter.in.web.dto.PaymentInitResponse;
import com.prata925.infrastructure.adapter.in.web.dto.PaymentStatusResponse;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteRequest;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteResponse;
import com.prata925.infrastructure.security.CurrentUserSupport;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CheckoutController implements CheckoutApi {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @Override
    public ResponseEntity<ShippingQuoteResponse> quoteShipping(ShippingQuoteRequest shippingQuoteRequest) {
        return ResponseEntity.ok(checkoutService.quoteShipping(shippingQuoteRequest));
    }

    @Override
    public ResponseEntity<OrderDetail> createOrder(CreateOrderRequest createOrderRequest, String idempotencyKey) {
        OrderDetail order = checkoutService.createOrder(
                CurrentUserSupport.requireCustomerId(), createOrderRequest, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @Override
    public ResponseEntity<PaymentInitResponse> initiatePayment(UUID orderId, PaymentInitRequest paymentInitRequest) {
        return ResponseEntity.ok(checkoutService.initiatePayment(
                CurrentUserSupport.requireCustomerId(), orderId, paymentInitRequest));
    }

    @Override
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(UUID orderId) {
        return ResponseEntity.ok(checkoutService.getPaymentStatus(CurrentUserSupport.requireCustomerId(), orderId));
    }
}
