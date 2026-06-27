package com.prata925.infrastructure.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class CartCookieService {

    public static final String CART_COOKIE_NAME = "pr_cart";

    private final SecurityProperties securityProperties;

    public CartCookieService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public Optional<String> readGuestToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        for (Cookie cookie : request.getCookies()) {
            if (CART_COOKIE_NAME.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                return Optional.of(cookie.getValue());
            }
        }
        return Optional.empty();
    }

    public void setGuestToken(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(CART_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(securityProperties.cookieSecure())
                .sameSite(securityProperties.cookieSameSite())
                .path("/")
                .maxAge(86_400L * 30)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    public String newGuestToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
