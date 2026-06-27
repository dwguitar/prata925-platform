package com.prata925.application.service;

import com.prata925.domain.exception.NotFoundException;
import com.prata925.domain.model.OrderRecord;
import com.prata925.domain.port.out.OrderRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.OrderDetail;
import com.prata925.infrastructure.adapter.in.web.dto.OrderSummary;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepositoryPort orderRepository;

    public OrderService(OrderRepositoryPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderSummary> listMyOrders(UUID customerId) {
        return orderRepository.findByCustomerId(customerId).stream()
                .map(DtoMapper::toOrderSummary)
                .toList();
    }

    public OrderDetail getOrder(UUID customerId, UUID orderId) {
        OrderRecord order = orderRepository
                .findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
        if (!order.customerId().equals(customerId)) {
            throw new NotFoundException("Pedido não encontrado");
        }
        return DtoMapper.toOrderDetail(order);
    }

    public List<OrderSummary> listAdminOrders(String status) {
        var statusFilter = status != null && !status.isBlank()
                ? java.util.Optional.of(com.prata925.domain.model.OrderStatus.valueOf(status))
                : java.util.Optional.<com.prata925.domain.model.OrderStatus>empty();
        return orderRepository.findAll(statusFilter).stream()
                .map(DtoMapper::toOrderSummary)
                .toList();
    }
}
