package com.prata925.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prata925.infrastructure.adapter.in.web.dto.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> LIMITED_PATHS = Set.of("/api/v1/auth/login", "/api/v1/auth/register");

    private final SecurityProperties securityProperties;
    private final AuthRateLimiter authRateLimiter;
    private final ObjectMapper objectMapper;

    public AuthRateLimitFilter(
            SecurityProperties securityProperties, AuthRateLimiter authRateLimiter, ObjectMapper objectMapper) {
        this.securityProperties = securityProperties;
        this.authRateLimiter = authRateLimiter;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        return !"POST".equalsIgnoreCase(request.getMethod()) || !LIMITED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        String key = ClientIpResolver.resolve(request) + "|" + request.getRequestURI();
        var blocked = authRateLimiter.tryConsume(key);
        if (blocked.isPresent()) {
            response.setStatus(429);
            response.setHeader("Retry-After", String.valueOf(blocked.getAsLong()));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ErrorResponse body = new ErrorResponse();
            body.setCode("TOO_MANY_REQUESTS");
            body.setMessage("Muitas tentativas. Aguarde e tente novamente.");
            body.setTimestamp(OffsetDateTime.now());
            objectMapper.writeValue(response.getOutputStream(), body);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
