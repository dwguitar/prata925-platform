package com.prata925.infrastructure.security;

import com.prata925.domain.model.CustomerRole;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUserSupport {

    private CurrentUserSupport() {}

    public static UUID requireCustomerId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UUID uuid) {
            return uuid;
        }
        throw new com.prata925.domain.exception.UnauthorizedException("Autenticação necessária");
    }

    public static boolean hasAdminOrOperatorRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> List.of("ROLE_ADMIN", "ROLE_OPERATOR").contains(a.getAuthority()));
    }

    public static CustomerRole currentRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .map(CustomerRole::valueOf)
                .findFirst()
                .orElse(CustomerRole.CUSTOMER);
    }
}
