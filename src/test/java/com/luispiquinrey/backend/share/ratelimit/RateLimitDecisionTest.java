package com.luispiquinrey.backend.share.ratelimit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitDecisionTest {

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldAllowWithoutWaiting() {
        RateLimitDecision decision = RateLimitDecision.allow();
        assertTrue(decision.allowed());
        assertEquals(Duration.ZERO, decision.retryAfter());
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldRejectWithRetryAfter() {
        RateLimitDecision decision = RateLimitDecision.reject(Duration.ofSeconds(5));
        assertFalse(decision.allowed());
        assertEquals(Duration.ofSeconds(5), decision.retryAfter());
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldRejectInconsistentDecisions() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimitDecision(true, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> RateLimitDecision.reject(Duration.ofSeconds(-1)));
        assertThrows(IllegalArgumentException.class, () -> RateLimitDecision.reject(null));
    }
}
