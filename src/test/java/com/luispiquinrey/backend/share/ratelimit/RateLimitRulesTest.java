package com.luispiquinrey.backend.share.ratelimit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RateLimitRulesTest {

    private static final RateLimitPolicy AUTHENTICATION = new RateLimitPolicy("authentication", 10, Duration.ofMinutes(1));
    private static final RateLimitPolicy APPLICATION = new RateLimitPolicy("application", 300, Duration.ofSeconds(30));
    private static final RateLimitRules RULES =
            new RateLimitRules(List.of(new RateLimitRule("/v1/auth/", AUTHENTICATION)), APPLICATION);

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldApplyMatchingRulePolicy() {
        assertEquals(AUTHENTICATION, RULES.policyFor("/v1/auth/login"));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldFallBackWhenNoRuleMatches() {
        assertEquals(APPLICATION, RULES.policyFor("/v1/notes"));
        assertEquals(APPLICATION, RULES.policyFor("/v1/authors"));
        assertEquals(APPLICATION, RULES.policyFor(null));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldExposeLongestWindow() {
        assertEquals(Duration.ofMinutes(1), RULES.longestWindow());
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldRejectInvalidRules() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimitRules(null, APPLICATION));
        assertThrows(IllegalArgumentException.class, () -> new RateLimitRules(List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new RateLimitRule("v1/auth", AUTHENTICATION));
        assertThrows(IllegalArgumentException.class, () -> new RateLimitRule("/v1/auth/", null));
    }
}
