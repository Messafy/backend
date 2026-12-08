package com.luispiquinrey.backend.share.ratelimit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RateLimitPolicyTest {

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldThrowIfNameIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimitPolicy(" ", 10, Duration.ofMinutes(1)));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldThrowIfCapacityIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimitPolicy("auth", 0, Duration.ofMinutes(1)));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldThrowIfWindowIsNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimitPolicy("auth", 10, Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new RateLimitPolicy("auth", 10, null));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldAcceptValidPolicy() {
        assertDoesNotThrow(() -> new RateLimitPolicy("auth", 10, Duration.ofMinutes(1)));
    }
}
