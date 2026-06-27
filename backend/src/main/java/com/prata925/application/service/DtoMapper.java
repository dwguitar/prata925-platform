package com.prata925.application.service;

import com.prata925.domain.model.CartItemRecord;
import com.prata925.domain.model.CartRecord;
import com.prata925.domain.model.CollectionRecord;
import com.prata925.domain.model.OrderRecord;
import com.prata925.domain.model.OrderTimelineRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.model.ProductVariantRecord;
import com.prata925.infrastructure.adapter.in.web.dto.Address;
import com.prata925.infrastructure.adapter.in.web.dto.CartItemView;
import com.prata925.infrastructure.adapter.in.web.dto.CartView;
import com.prata925.infrastructure.adapter.in.web.dto.CollectionSummary;
import com.prata925.infrastructure.adapter.in.web.dto.OrderDetail;
import com.prata925.infrastructure.adapter.in.web.dto.OrderSummary;
import com.prata925.infrastructure.adapter.in.web.dto.OrderTimelineEntry;
import com.prata925.infrastructure.adapter.in.web.dto.ProductDetail;
import com.prata925.infrastructure.adapter.in.web.dto.ProductSummary;
import com.prata925.infrastructure.adapter.in.web.dto.ProductVariant;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {}

    public static CollectionSummary toCollectionSummary(CollectionRecord record) {
        CollectionSummary dto = new CollectionSummary();
        dto.setSlug(record.slug());
        dto.setName(record.name());
        dto.setDescription(record.description());
        dto.setImageUrl(record.imageUrl());
        return dto;
    }

    public static ProductSummary toProductSummary(ProductRecord record) {
        ProductSummary dto = new ProductSummary();
        dto.setId(record.id());
        dto.setSlug(record.slug());
        dto.setName(record.name());
        dto.setPriceCents(record.priceCents());
        dto.setImageUrl(record.imageUrl());
        dto.setInStock(record.stock() > 0);
        dto.setCollectionSlug(record.collectionSlug());
        return dto;
    }

    public static ProductDetail toProductDetail(ProductRecord record) {
        ProductDetail dto = new ProductDetail();
        dto.setId(record.id());
        dto.setSlug(record.slug());
        dto.setName(record.name());
        dto.setDescription(record.description());
        dto.setPriceCents(record.priceCents());
        dto.setCertification925(record.certification925());
        dto.setInStock(record.stock());
        dto.setImages(record.images());
        dto.setCollectionSlug(record.collectionSlug());
        dto.setVariants(record.variants().stream().map(DtoMapper::toVariant).toList());
        return dto;
    }

    private static ProductVariant toVariant(ProductVariantRecord record) {
        ProductVariant dto = new ProductVariant();
        dto.setId(record.id());
        dto.setSku(record.sku());
        dto.setLabel(record.label());
        dto.setPriceCents(record.priceCents());
        dto.setStock(record.stock());
        return dto;
    }

    public static CartView toCartView(CartRecord cart) {
        CartView dto = new CartView();
        dto.setCartId(cart.id());
        dto.setItems(cart.items().stream().map(DtoMapper::toCartItem).toList());
        dto.setSubtotalCents(cart.items().stream()
                .mapToLong(i -> i.unitPriceCents() * i.quantity())
                .sum());
        return dto;
    }

    private static CartItemView toCartItem(CartItemRecord item) {
        CartItemView dto = new CartItemView();
        dto.setItemId(item.itemId());
        dto.setProductId(item.productId());
        dto.setProductName(item.productName());
        dto.setVariantId(item.variantId());
        dto.setQuantity(item.quantity());
        dto.setUnitPriceCents(item.unitPriceCents());
        dto.setImageUrl(item.imageUrl());
        return dto;
    }

    public static OrderSummary toOrderSummary(OrderRecord order) {
        OrderSummary dto = new OrderSummary();
        dto.setOrderId(order.id());
        dto.setStatus(order.status().name());
        dto.setTotalCents(order.totalCents());
        dto.setCreatedAt(order.createdAt().atOffset(java.time.ZoneOffset.UTC));
        return dto;
    }

    public static OrderDetail toOrderDetail(OrderRecord order) {
        OrderDetail dto = new OrderDetail();
        dto.setOrderId(order.id());
        dto.setStatus(order.status().name());
        dto.setSubtotalCents(order.subtotalCents());
        dto.setShippingCents(order.shippingCents());
        dto.setTotalCents(order.totalCents());
        dto.setTrackingCode(order.trackingCode());
        dto.setItems(order.items().stream().map(i -> {
            CartItemView item = new CartItemView();
            item.setProductId(i.productId());
            item.setVariantId(i.variantId());
            item.setProductName(i.productName());
            item.setQuantity(i.quantity());
            item.setUnitPriceCents(i.unitPriceCents());
            return item;
        }).toList());
        dto.setTimeline(order.timeline().stream().map(DtoMapper::toTimeline).toList());
        return dto;
    }

    private static OrderTimelineEntry toTimeline(OrderTimelineRecord record) {
        OrderTimelineEntry dto = new OrderTimelineEntry();
        dto.setStatus(record.status());
        dto.setMessage(record.message());
        dto.setOccurredAt(record.occurredAt().atOffset(java.time.ZoneOffset.UTC));
        return dto;
    }

    public static com.prata925.infrastructure.adapter.in.web.dto.Address toAddressDto(
            com.prata925.domain.model.Address address) {
        com.prata925.infrastructure.adapter.in.web.dto.Address dto =
                new com.prata925.infrastructure.adapter.in.web.dto.Address();
        dto.setId(address.id());
        dto.setLabel(address.label());
        dto.setStreet(address.street());
        dto.setNumber(address.number());
        dto.setComplement(address.complement());
        dto.setNeighborhood(address.neighborhood());
        dto.setCity(address.city());
        dto.setState(address.state());
        dto.setZipCode(address.zipCode());
        return dto;
    }
}
