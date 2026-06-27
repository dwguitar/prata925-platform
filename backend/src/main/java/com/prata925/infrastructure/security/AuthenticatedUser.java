package com.prata925.infrastructure.security;

import com.prata925.domain.model.CustomerRole;
import java.util.UUID;

public record AuthenticatedUser(UUID customerId, String email, CustomerRole role) {}
