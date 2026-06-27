package com.prata925.infrastructure.security;

import java.time.Instant;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.ConcurrentHashMap;

public class AuthRateLimiter {

    private final int maxRequests;
    private final int windowSeconds;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public AuthRateLimiter(int maxRequests, int windowSeconds) {
        this.maxRequests = maxRequests;
        this.windowSeconds = windowSeconds;
    }

    public OptionalLong tryConsume(String key) {
        long now = Instant.now().getEpochSecond();
        Window window = windows.computeIfAbsent(key, k -> new Window(now, 0));
        synchronized (window) {
            if (now - window.startEpochSecond >= windowSeconds) {
                window.startEpochSecond = now;
                window.count = 0;
            }
            if (window.count >= maxRequests) {
                long retryAfter = windowSeconds - (now - window.startEpochSecond);
                return OptionalLong.of(Math.max(1, retryAfter));
            }
            window.count++;
            return OptionalLong.empty();
        }
    }

    private static final class Window {
        private long startEpochSecond;
        private int count;

        private Window(long startEpochSecond, int count) {
            this.startEpochSecond = startEpochSecond;
            this.count = count;
        }
    }
}
