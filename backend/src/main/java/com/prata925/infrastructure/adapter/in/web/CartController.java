package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.CartService;
import com.prata925.infrastructure.adapter.in.web.api.CartApi;
import com.prata925.infrastructure.adapter.in.web.dto.AddCartItemRequest;
import com.prata925.infrastructure.adapter.in.web.dto.CartView;
import com.prata925.infrastructure.adapter.in.web.dto.UpdateCartItemRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CartController implements CartApi {

    private final CartService cartService;
    private final HttpServletRequest request;
    private final HttpServletResponse response;

    public CartController(CartService cartService, HttpServletRequest request, HttpServletResponse response) {
        this.cartService = cartService;
        this.request = request;
        this.response = response;
    }

    @Override
    public ResponseEntity<CartView> getCart() {
        return ResponseEntity.ok(cartService.getCart(request, response, currentCustomerId()));
    }

    @Override
    public ResponseEntity<CartView> addCartItem(AddCartItemRequest addCartItemRequest) {
        return ResponseEntity.ok(cartService.addItem(addCartItemRequest, request, response, currentCustomerId()));
    }

    @Override
    public ResponseEntity<CartView> updateCartItem(UUID itemId, UpdateCartItemRequest updateCartItemRequest) {
        return ResponseEntity.ok(
                cartService.updateItem(itemId, updateCartItemRequest, request, response, currentCustomerId()));
    }

    @Override
    public ResponseEntity<CartView> removeCartItem(UUID itemId) {
        return ResponseEntity.ok(cartService.removeItem(itemId, request, response, currentCustomerId()));
    }

    private Optional<UUID> currentCustomerId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UUID uuid) {
            return Optional.of(uuid);
        }
        return Optional.empty();
    }
}
