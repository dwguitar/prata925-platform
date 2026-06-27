package com.prata925.application.service;

import com.prata925.domain.exception.BadRequestException;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingOption;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteRequest;
import com.prata925.infrastructure.adapter.in.web.dto.ShippingQuoteResponse;
import com.prata925.infrastructure.config.AppProperties;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ShippingService {

    private static final Set<String> NE_STATES = Set.of("AL", "BA", "CE", "MA", "PB", "PE", "PI", "RN", "SE");

    private final AppProperties appProperties;

    public ShippingService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public ShippingQuoteResponse quote(ShippingQuoteRequest request) {
        String zip = normalizeZip(request.getZipCode());
        ShippingQuoteResponse response = new ShippingQuoteResponse();
        response.setOptions(List.of(resolveOption(zip, null, null).toDto()));
        return response;
    }

    public ShippingOptionRecord resolveOption(String zipCode, String state, String shippingCode) {
        String zip = normalizeZip(zipCode);
        String prefix = zip.length() >= 2 ? zip.substring(0, 2) : zip;
        String rmrPrefixes = appProperties.shipping() != null ? appProperties.shipping().rmrZipPrefixes() : "50,51,52,53,54";
        boolean isRmr = Arrays.stream(rmrPrefixes.split(",")).map(String::trim).anyMatch(prefix::startsWith);
        if (isRmr) {
            return new ShippingOptionRecord("RMR_MOTOBOY", "Motoboy Recife (mesmo dia)", 1500L, 0);
        }
        if (state != null && NE_STATES.contains(state.toUpperCase())) {
            return new ShippingOptionRecord("NE_STANDARD", "Entrega Nordeste", 2500L, 3);
        }
        if (state == null && isNordesteZip(prefix)) {
            return new ShippingOptionRecord("NE_STANDARD", "Entrega Nordeste", 2500L, 3);
        }
        return new ShippingOptionRecord("BR_STANDARD", "Entrega Nacional", 4500L, 7);
    }

    public ShippingOptionRecord resolveByCode(String zipCode, String state, String code) {
        ShippingOptionRecord option = resolveOption(zipCode, state, code);
        if (code != null && !code.equals(option.code())) {
            throw new BadRequestException("Opção de frete inválida");
        }
        return option;
    }

    private boolean isNordesteZip(String prefix) {
        try {
            int value = Integer.parseInt(prefix);
            return value >= 40 && value <= 59;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String normalizeZip(String zipCode) {
        return zipCode.replaceAll("\\D", "");
    }

    public record ShippingOptionRecord(String code, String label, long priceCents, int estimatedDays) {
        ShippingOption toDto() {
            ShippingOption option = new ShippingOption();
            option.setCode(code);
            option.setLabel(label);
            option.setPriceCents(priceCents);
            option.setEstimatedDays(estimatedDays);
            return option;
        }
    }
}
