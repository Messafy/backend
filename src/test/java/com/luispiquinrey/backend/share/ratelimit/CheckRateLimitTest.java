package com.luispiquinrey.backend.share.ratelimit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckRateLimitTest {

    private static final RateLimitPolicy AUTHENTICATION = new RateLimitPolicy("authentication", 10, Duration.ofMinutes(1));
    private static final RateLimitPolicy APPLICATION = new RateLimitPolicy("application", 300, Duration.ofMinutes(1));
    private static final ClientAddress CLIENT = new ClientAddress("203.0.113.7");

    @Mock
    private RateLimiter rateLimiter;

    private CheckRateLimit checkRateLimit() {
        RateLimitRules rules = new RateLimitRules(List.of(new RateLimitRule("/v1/auth/", AUTHENTICATION)), APPLICATION);
        return new CheckRateLimit(rules, rateLimiter);
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldConsumeFromThePolicyMatchingThePath() {
        RateLimitDecision rejected = RateLimitDecision.reject(Duration.ofSeconds(6));
        when(rateLimiter.tryConsume(AUTHENTICATION, CLIENT)).thenReturn(rejected);

        assertEquals(rejected, checkRateLimit().check("/v1/auth/login", CLIENT));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldConsumeFromTheFallbackPolicyForOtherPaths() {
        when(rateLimiter.tryConsume(APPLICATION, CLIENT)).thenReturn(RateLimitDecision.allow());

        assertEquals(RateLimitDecision.allow(), checkRateLimit().check("/v1/notes", CLIENT));
    }
}
