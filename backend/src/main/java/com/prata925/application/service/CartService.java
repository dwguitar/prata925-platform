package com.prata925.application.service;

import com.prata925.domain.exception.BadRequestException;
import com.prata925.domain.exception.NotFoundException;
import com.prata925.domain.model.CartItemRecord;
import com.prata925.domain.model.CartRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.port.out.CartRepositoryPort;
import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.domain.port.out.StockReservationPort;
import com.prata925.infrastructure.adapter.in.web.dto.AddCartItemRequest;
import com.prata925.infrastructure.adapter.in.web.dto.CartView;
import com.prata925.infrastructure.adapter.in.web.dto.UpdateCartItemRequest;
import com.prata925.infrastructure.security.CartCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CartService {

    private static final long RESERVATION_TTL_MINUTES = 15;

    private final CartRepositoryPort cartRepository;
    private final CatalogRepositoryPort catalogRepository;
    private final StockReservationPort stockReservationPort;
    private final CartCookieService cartCookieService;

    public CartService(
            CartRepositoryPort cartRepository,
            CatalogRepositoryPort catalogRepository,
            StockReservationPort stockReservationPort,
            CartCookieService cartCookieService) {
        this.cartRepository = cartRepository;
        this.catalogRepository = catalogRepository;
        this.stockReservationPort = stockReservationPort;
        this.cartCookieService = cartCookieService;
    }

    public CartView getCart(HttpServletRequest request, HttpServletResponse response, Optional<UUID> customerId) {
        CartRecord cart = resolveCart(request, response, customerId);
        return DtoMapper.toCartView(cart);
    }

    public CartView addItem(
            AddCartItemRequest req,
            HttpServletRequest request,
            HttpServletResponse response,
            Optional<UUID> customerId) {
        ProductRecord product = catalogRepository
                .findById(req.getProductId())
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
        int available = stockReservationPort.availableStock(product.stock(), product.id(), req.getVariantId());
        if (available < req.getQuantity()) {
            throw new BadRequestException("Estoque insuficiente");
        }
        CartRecord cart = resolveCart(request, response, customerId);
        Optional<CartItemRecord> existing = cart.items().stream()
                .filter(i -> i.productId().equals(req.getProductId())
                        && java.util.Objects.equals(i.variantId(), req.getVariantId()))
                .findFirst();
        if (existing.isPresent()) {
            int newQty = existing.get().quantity() + req.getQuantity();
            cartRepository.updateItemQuantity(existing.get().itemId(), newQty);
            stockReservationPort.reserve(product.id(), req.getVariantId(), cart.id(), req.getQuantity(), RESERVATION_TTL_MINUTES);
        } else {
            cartRepository.addItem(
                    cart.id(),
                    product.id(),
                    req.getVariantId(),
                    req.getQuantity(),
                    product.priceCents(),
                    product.name(),
                    product.imageUrl());
            stockReservationPort.reserve(product.id(), req.getVariantId(), cart.id(), req.getQuantity(), RESERVATION_TTL_MINUTES);
        }
        return DtoMapper.toCartView(cartRepository.loadCartWithItems(cart.id()));
    }

    public CartView updateItem(
            UUID itemId, UpdateCartItemRequest req, HttpServletRequest request, HttpServletResponse response, Optional<UUID> customerId) {
        CartRecord cart = resolveCart(request, response, customerId);
        CartItemRecord item = cart.items().stream()
                .filter(i -> i.itemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Item não encontrado"));
        if (req.getQuantity() == 0) {
            cartRepository.removeItem(itemId);
            stockReservationPort.release(item.productId(), item.variantId(), cart.id(), item.quantity());
        } else {
            int delta = req.getQuantity() - item.quantity();
            if (delta > 0) {
                ProductRecord product = catalogRepository.findById(item.productId()).orElseThrow();
                int available = stockReservationPort.availableStock(product.stock(), product.id(), item.variantId());
                if (available < delta) {
                    throw new BadRequestException("Estoque insuficiente");
                }
                stockReservationPort.reserve(product.id(), item.variantId(), cart.id(), delta, RESERVATION_TTL_MINUTES);
            } else if (delta < 0) {
                stockReservationPort.release(item.productId(), item.variantId(), cart.id(), -delta);
            }
            cartRepository.updateItemQuantity(itemId, req.getQuantity());
        }
        return DtoMapper.toCartView(cartRepository.loadCartWithItems(cart.id()));
    }

    public CartView removeItem(
            UUID itemId, HttpServletRequest request, HttpServletResponse response, Optional<UUID> customerId) {
        CartRecord cart = resolveCart(request, response, customerId);
        CartItemRecord item = cart.items().stream()
                .filter(i -> i.itemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Item não encontrado"));
        cartRepository.removeItem(itemId);
        stockReservationPort.release(item.productId(), item.variantId(), cart.id(), item.quantity());
        return DtoMapper.toCartView(cartRepository.loadCartWithItems(cart.id()));
    }

    private CartRecord resolveCart(HttpServletRequest request, HttpServletResponse response, Optional<UUID> customerId) {
        if (customerId.isPresent()) {
            return cartRepository
                    .findByCustomerId(customerId.get())
                    .orElseGet(() -> cartRepository.createCustomerCart(customerId.get()));
        }
        String guestToken = cartCookieService
                .readGuestToken(request)
                .orElseGet(() -> {
                    String token = cartCookieService.newGuestToken();
                    cartCookieService.setGuestToken(response, token);
                    return token;
                });
        return cartRepository.findByGuestToken(guestToken).orElseGet(() -> cartRepository.createGuestCart(guestToken));
    }
}
