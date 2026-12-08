package com.luispiquinrey.backend.share.ratelimit.infrastructure;

import com.luispiquinrey.backend.share.ratelimit.ClientAddress;
import com.luispiquinrey.backend.share.ratelimit.RateLimitDecision;
import com.luispiquinrey.backend.share.ratelimit.RateLimitPolicy;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Bucket4jRateLimiterTest {

    private static final RateLimitPolicy POLICY = new RateLimitPolicy("authentication", 2, Duration.ofMinutes(1));
    private static final RateLimitPolicy OTHER_POLICY = new RateLimitPolicy("application", 2, Duration.ofMinutes(1));
    private static final ClientAddress CLIENT = new ClientAddress("203.0.113.7");
    private static final ClientAddress OTHER_CLIENT = new ClientAddress("198.51.100.4");

    private final Bucket4jRateLimiter rateLimiter = new Bucket4jRateLimiter(Duration.ofMinutes(1), 100);

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldRejectOnceCapacityIsExhausted() {
        assertTrue(rateLimiter.tryConsume(POLICY, CLIENT).allowed());
        assertTrue(rateLimiter.tryConsume(POLICY, CLIENT).allowed());

        RateLimitDecision decision = rateLimiter.tryConsume(POLICY, CLIENT);

        assertFalse(decision.allowed());
        assertTrue(decision.retryAfter().compareTo(Duration.ZERO) > 0);
        assertTrue(decision.retryAfter().compareTo(Duration.ofMinutes(1)) <= 0);
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldTrackClientsIndependently() {
        rateLimiter.tryConsume(POLICY, CLIENT);
        rateLimiter.tryConsume(POLICY, CLIENT);

        assertTrue(rateLimiter.tryConsume(POLICY, OTHER_CLIENT).allowed());
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldTrackPoliciesIndependently() {
        rateLimiter.tryConsume(POLICY, CLIENT);
        rateLimiter.tryConsume(POLICY, CLIENT);

        assertTrue(rateLimiter.tryConsume(OTHER_POLICY, CLIENT).allowed());
    }
}
