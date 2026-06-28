package com.prata925.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepositoryPort cartRepository;

    @Mock
    private CatalogRepositoryPort catalogRepository;

    @Mock
    private StockReservationPort stockReservationPort;

    @Mock
    private CartCookieService cartCookieService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    private CartService cartService;

    private final UUID productId = UUID.randomUUID();
    private final UUID variantId = UUID.randomUUID();
    private final UUID cartId = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRepository, catalogRepository, stockReservationPort, cartCookieService);
    }

    @Test
    void addItemCreatesNewLineInGuestCart() {
        String guestToken = "abc123";
        ProductRecord product = sampleProduct(10);
        AddCartItemRequest req = addRequest(2);

        when(catalogRepository.findById(productId)).thenReturn(Optional.of(product));
        when(stockReservationPort.availableStock(10, productId, variantId)).thenReturn(10);
        when(cartCookieService.readGuestToken(request)).thenReturn(Optional.of(guestToken));
        when(cartRepository.findByGuestToken(guestToken))
                .thenReturn(Optional.of(new CartRecord(cartId, null, guestToken, List.of())));
        when(cartRepository.addItem(eq(cartId), eq(productId), eq(variantId), eq(2), eq(5000L), eq("Anel Prata"), eq("img.jpg")))
                .thenReturn(new CartItemRecord(UUID.randomUUID(), productId, "Anel Prata", variantId, 2, 5000L, "img.jpg"));
        when(cartRepository.loadCartWithItems(cartId))
                .thenReturn(new CartRecord(
                        cartId,
                        null,
                        guestToken,
                        List.of(new CartItemRecord(
                                UUID.randomUUID(), productId, "Anel Prata", variantId, 2, 5000L, "img.jpg"))));

        CartView view = cartService.addItem(req, request, response, Optional.empty());

        assertThat(view.getItems()).hasSize(1);
        assertThat(view.getItems().getFirst().getQuantity()).isEqualTo(2);
        verify(stockReservationPort).reserve(productId, variantId, cartId, 2, 15L);
    }

    @Test
    void addItemIncrementsExistingLine() {
        UUID itemId = UUID.randomUUID();
        ProductRecord product = sampleProduct(10);
        AddCartItemRequest req = addRequest(1);
        CartItemRecord existing = new CartItemRecord(itemId, productId, "Anel Prata", variantId, 2, 5000L, "img.jpg");

        when(catalogRepository.findById(productId)).thenReturn(Optional.of(product));
        when(stockReservationPort.availableStock(10, productId, variantId)).thenReturn(10);
        when(cartRepository.findByCustomerId(customerId))
                .thenReturn(Optional.of(new CartRecord(cartId, customerId, null, List.of(existing))));
        when(cartRepository.loadCartWithItems(cartId))
                .thenReturn(new CartRecord(
                        cartId,
                        customerId,
                        null,
                        List.of(new CartItemRecord(itemId, productId, "Anel Prata", variantId, 3, 5000L, "img.jpg"))));

        CartView view = cartService.addItem(req, request, response, Optional.of(customerId));

        assertThat(view.getItems().getFirst().getQuantity()).isEqualTo(3);
        verify(cartRepository).updateItemQuantity(itemId, 3);
        verify(cartRepository, never()).addItem(any(), any(), any(), anyInt(), anyLong(), any(), any());
        verify(stockReservationPort).reserve(productId, variantId, cartId, 1, 15L);
    }

    @Test
    void addItemRejectsUnknownProduct() {
        AddCartItemRequest req = addRequest(1);
        when(catalogRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addItem(req, request, response, Optional.empty()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Produto não encontrado");
    }

    @Test
    void addItemRejectsInsufficientStock() {
        ProductRecord product = sampleProduct(1);
        AddCartItemRequest req = addRequest(2);

        when(catalogRepository.findById(productId)).thenReturn(Optional.of(product));
        when(stockReservationPort.availableStock(1, productId, variantId)).thenReturn(1);

        assertThatThrownBy(() -> cartService.addItem(req, request, response, Optional.empty()))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Estoque insuficiente");
    }

    @Test
    void updateItemIncreasesQuantityAndReservesStock() {
        UUID itemId = UUID.randomUUID();
        ProductRecord product = sampleProduct(10);
        CartItemRecord item = new CartItemRecord(itemId, productId, "Anel Prata", variantId, 2, 5000L, "img.jpg");

        when(cartRepository.findByCustomerId(customerId))
                .thenReturn(Optional.of(new CartRecord(cartId, customerId, null, List.of(item))));
        when(catalogRepository.findById(productId)).thenReturn(Optional.of(product));
        when(stockReservationPort.availableStock(10, productId, variantId)).thenReturn(5);
        when(cartRepository.loadCartWithItems(cartId))
                .thenReturn(new CartRecord(
                        cartId,
                        customerId,
                        null,
                        List.of(new CartItemRecord(itemId, productId, "Anel Prata", variantId, 4, 5000L, "img.jpg"))));

        UpdateCartItemRequest req = new UpdateCartItemRequest();
        req.setQuantity(4);
        CartView view = cartService.updateItem(itemId, req, request, response, Optional.of(customerId));

        assertThat(view.getItems().getFirst().getQuantity()).isEqualTo(4);
        verify(stockReservationPort).reserve(productId, variantId, cartId, 2, 15L);
        verify(cartRepository).updateItemQuantity(itemId, 4);
    }

    @Test
    void updateItemDecreasesQuantityAndReleasesStock() {
        UUID itemId = UUID.randomUUID();
        CartItemRecord item = new CartItemRecord(itemId, productId, "Anel Prata", variantId, 3, 5000L, "img.jpg");

        when(cartRepository.findByCustomerId(customerId))
                .thenReturn(Optional.of(new CartRecord(cartId, customerId, null, List.of(item))));
        when(cartRepository.loadCartWithItems(cartId))
                .thenReturn(new CartRecord(
                        cartId,
                        customerId,
                        null,
                        List.of(new CartItemRecord(itemId, productId, "Anel Prata", variantId, 1, 5000L, "img.jpg"))));

        UpdateCartItemRequest req = new UpdateCartItemRequest();
        req.setQuantity(1);
        cartService.updateItem(itemId, req, request, response, Optional.of(customerId));

        verify(stockReservationPort).release(productId, variantId, cartId, 2);
        verify(cartRepository).updateItemQuantity(itemId, 1);
    }

    @Test
    void updateItemWithZeroQuantityRemovesLine() {
        UUID itemId = UUID.randomUUID();
        CartItemRecord item = new CartItemRecord(itemId, productId, "Anel Prata", variantId, 2, 5000L, "img.jpg");

        when(cartRepository.findByCustomerId(customerId))
                .thenReturn(Optional.of(new CartRecord(cartId, customerId, null, List.of(item))));
        when(cartRepository.loadCartWithItems(cartId))
                .thenReturn(new CartRecord(cartId, customerId, null, List.of()));

        UpdateCartItemRequest req = new UpdateCartItemRequest();
        req.setQuantity(0);
        CartView view = cartService.updateItem(itemId, req, request, response, Optional.of(customerId));

        assertThat(view.getItems()).isEmpty();
        verify(cartRepository).removeItem(itemId);
        verify(stockReservationPort).release(productId, variantId, cartId, 2);
    }

    @Test
    void removeItemReleasesStock() {
        UUID itemId = UUID.randomUUID();
        CartItemRecord item = new CartItemRecord(itemId, productId, "Anel Prata", variantId, 2, 5000L, "img.jpg");

        when(cartRepository.findByCustomerId(customerId))
                .thenReturn(Optional.of(new CartRecord(cartId, customerId, null, List.of(item))));
        when(cartRepository.loadCartWithItems(cartId))
                .thenReturn(new CartRecord(cartId, customerId, null, List.of()));

        cartService.removeItem(itemId, request, response, Optional.of(customerId));

        verify(cartRepository).removeItem(itemId);
        verify(stockReservationPort).release(productId, variantId, cartId, 2);
    }

    @Test
    void getCartCreatesGuestCartWhenCookieMissing() {
        String newToken = "newtoken";
        when(cartCookieService.readGuestToken(request)).thenReturn(Optional.empty());
        when(cartCookieService.newGuestToken()).thenReturn(newToken);
        when(cartRepository.findByGuestToken(newToken)).thenReturn(Optional.empty());
        when(cartRepository.createGuestCart(newToken)).thenReturn(new CartRecord(cartId, null, newToken, List.of()));

        CartView view = cartService.getCart(request, response, Optional.empty());

        assertThat(view.getItems()).isEmpty();
        verify(cartCookieService).setGuestToken(response, newToken);
    }

    private AddCartItemRequest addRequest(int quantity) {
        AddCartItemRequest req = new AddCartItemRequest();
        req.setProductId(productId);
        req.setVariantId(variantId);
        req.setQuantity(quantity);
        return req;
    }

    private ProductRecord sampleProduct(int stock) {
        return new ProductRecord(
                productId,
                "anel-prata",
                "Anel Prata",
                "Descrição",
                5000L,
                2000L,
                stock,
                true,
                true,
                "colecoes",
                "img.jpg",
                List.of(),
                List.of("img.jpg"));
    }
}
