package com.prata925.infrastructure.security;

import com.prata925.infrastructure.config.AppProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(AppProperties.class)
public class SecurityProperties {

    private final AppProperties appProperties;

    public SecurityProperties(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public boolean enabled() {
        return appProperties.security() == null || appProperties.security().enabled();
    }

    public String jwtSecret() {
        if (appProperties.security() == null || appProperties.security().jwt() == null) {
            return null;
        }
        return appProperties.security().jwt().secret();
    }

    public AppProperties.Security.Cookie cookie() {
        return appProperties.security() != null ? appProperties.security().cookie() : null;
    }

    public int rateLimitMaxRequests() {
        if (appProperties.security() == null || appProperties.security().rateLimit() == null) {
            return 10;
        }
        return appProperties.security().rateLimit().maxRequestsOrDefault();
    }

    public int rateLimitWindowSeconds() {
        if (appProperties.security() == null || appProperties.security().rateLimit() == null) {
            return 60;
        }
        return appProperties.security().rateLimit().windowSecondsOrDefault();
    }

    public String accessCookieName() {
        AppProperties.Security.Cookie c = cookie();
        return c != null && c.accessName() != null ? c.accessName() : "pr_access";
    }

    public String refreshCookieName() {
        AppProperties.Security.Cookie c = cookie();
        return c != null && c.refreshName() != null ? c.refreshName() : "pr_refresh";
    }

    public boolean cookieSecure() {
        AppProperties.Security.Cookie c = cookie();
        return c != null && c.secure();
    }

    public String cookieSameSite() {
        AppProperties.Security.Cookie c = cookie();
        return c != null && c.sameSite() != null ? c.sameSite() : "Lax";
    }

    public int accessExpirationMinutes() {
        AppProperties.Security.Cookie c = cookie();
        return c != null && c.accessExpirationMinutes() > 0 ? c.accessExpirationMinutes() : 30;
    }

    public int refreshExpirationDays() {
        AppProperties.Security.Cookie c = cookie();
        return c != null && c.refreshExpirationDays() > 0 ? c.refreshExpirationDays() : 14;
    }
}
