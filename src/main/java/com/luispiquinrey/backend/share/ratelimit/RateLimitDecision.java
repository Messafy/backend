package com.luispiquinrey.backend.share.ratelimit;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.Duration;

@ValueObject
public record RateLimitDecision(boolean allowed, Duration retryAfter) {

    public RateLimitDecision {
        if (retryAfter == null || retryAfter.isNegative()) {
            throw new IllegalArgumentException("retry after cannot be negative");
        }
        if (allowed && !retryAfter.isZero()) {
            throw new IllegalArgumentException("an allowed request has nothing to wait for");
        }
    }

    public static RateLimitDecision allow() {
        return new RateLimitDecision(true, Duration.ZERO);
    }

    public static RateLimitDecision reject(Duration retryAfter) {
        return new RateLimitDecision(false, retryAfter);
    }
}
