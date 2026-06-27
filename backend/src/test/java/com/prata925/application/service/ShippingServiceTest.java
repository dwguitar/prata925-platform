package com.prata925.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteRequest;
import com.prata925.infrastructure.config.AppProperties;
import org.junit.jupiter.api.Test;

class ShippingServiceTest {

    private final ShippingService shippingService =
            new ShippingService(new AppProperties(null, null, null, new AppProperties.Shipping("50,51,52,53,54"), null, null, null, null, null));

    @Test
    void rmrZipReturnsSameDayMotoboy() {
        var option = shippingService.resolveOption("51000-000", null, null);
        assertThat(option.code()).isEqualTo("RMR_MOTOBOY");
        assertThat(option.priceCents()).isEqualTo(1500L);
        assertThat(option.estimatedDays()).isZero();
    }

    @Test
    void nordesteStateReturnsThreeDayShipping() {
        var option = shippingService.resolveOption("58000-000", "PB", null);
        assertThat(option.code()).isEqualTo("NE_STANDARD");
        assertThat(option.priceCents()).isEqualTo(2500L);
        assertThat(option.estimatedDays()).isEqualTo(3);
    }

    @Test
    void otherRegionsReturnNationalShipping() {
        var option = shippingService.resolveOption("01000-000", "SP", null);
        assertThat(option.code()).isEqualTo("BR_STANDARD");
        assertThat(option.priceCents()).isEqualTo(4500L);
        assertThat(option.estimatedDays()).isEqualTo(7);
    }

    @Test
    void quoteEndpointBuildsResponse() {
        ShippingQuoteRequest request = new ShippingQuoteRequest();
        request.setZipCode("51000-000");
        var response = shippingService.quote(request);
        assertThat(response.getOptions()).hasSize(1);
        assertThat(response.getOptions().getFirst().getPriceCents()).isEqualTo(1500L);
    }
}
