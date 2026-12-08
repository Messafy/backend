package com.luispiquinrey.backend.share.ratelimit;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.Duration;

@ValueObject
public record RateLimitPolicy(String name, long capacity, Duration window) {

    public RateLimitPolicy {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("rate limit policy name cannot be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("rate limit capacity must be positive");
        }
        if (window == null || window.isNegative() || window.isZero()) {
            throw new IllegalArgumentException("rate limit window must be positive");
        }
    }
}
