package com.luispiquinrey.backend.share.ratelimit;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record RateLimitRule(String pathPrefix, RateLimitPolicy policy) {

    public RateLimitRule {
        if (pathPrefix == null || !pathPrefix.startsWith("/")) {
            throw new IllegalArgumentException("rate limit path prefix must start with /");
        }
        if (policy == null) {
            throw new IllegalArgumentException("rate limit rule requires a policy");
        }
    }

    public boolean appliesTo(String path) {
        return path != null && path.startsWith(pathPrefix);
    }
}
