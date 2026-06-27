package com.prata925.infrastructure.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class AuthCookieService {

    private final SecurityProperties securityProperties;

    public AuthCookieService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }

    public HttpHeaders sessionHeaders(String accessToken, String refreshToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, accessCookie(accessToken).toString());
        headers.add(HttpHeaders.SET_COOKIE, refreshCookie(refreshToken).toString());
        return headers;
    }

    public HttpHeaders clearSessionHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, clearCookie(securityProperties.accessCookieName(), "/api").toString());
        headers.add(HttpHeaders.SET_COOKIE, clearCookie(securityProperties.refreshCookieName(), "/api/v1/auth").toString());
        return headers;
    }

    public Optional<String> readAccessToken(HttpServletRequest request) {
        return readCookie(request, securityProperties.accessCookieName());
    }

    public Optional<String> readRefreshToken(HttpServletRequest request) {
        return readCookie(request, securityProperties.refreshCookieName());
    }

    private Optional<String> readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        for (Cookie cookie : request.getCookies()) {
            if (name.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                return Optional.of(cookie.getValue());
            }
        }
        return Optional.empty();
    }

    private ResponseCookie accessCookie(String value) {
        return ResponseCookie.from(securityProperties.accessCookieName(), value)
                .httpOnly(true)
                .secure(securityProperties.cookieSecure())
                .sameSite(securityProperties.cookieSameSite())
                .path("/api")
                .maxAge(securityProperties.accessExpirationMinutes() * 60L)
                .build();
    }

    private ResponseCookie refreshCookie(String value) {
        return ResponseCookie.from(securityProperties.refreshCookieName(), value)
                .httpOnly(true)
                .secure(securityProperties.cookieSecure())
                .sameSite(securityProperties.cookieSameSite())
                .path("/api/v1/auth")
                .maxAge(securityProperties.refreshExpirationDays() * 86_400L)
                .build();
    }

    private ResponseCookie clearCookie(String name, String path) {
        return ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(securityProperties.cookieSecure())
                .sameSite(securityProperties.cookieSameSite())
                .path(path)
                .maxAge(0)
                .build();
    }
}
