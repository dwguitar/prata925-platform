package com.prata925.domain.model;

import java.util.UUID;

public record Address(
        UUID id,
        UUID customerId,
        String label,
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        String zipCode) {}
