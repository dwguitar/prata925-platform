package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.OrderService;
import com.prata925.infrastructure.adapter.in.web.api.OrdersApi;
import com.prata925.infrastructure.adapter.in.web.dto.OrderDetail;
import com.prata925.infrastructure.adapter.in.web.dto.OrderSummary;
import com.prata925.infrastructure.security.CurrentUserSupport;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrdersController implements OrdersApi {

    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public ResponseEntity<List<OrderSummary>> listMyOrders() {
        return ResponseEntity.ok(orderService.listMyOrders(CurrentUserSupport.requireCustomerId()));
    }

    @Override
    public ResponseEntity<OrderDetail> getOrder(UUID orderId) {
        return ResponseEntity.ok(orderService.getOrder(CurrentUserSupport.requireCustomerId(), orderId));
    }
}
