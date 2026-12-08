package com.luispiquinrey.backend.share.ratelimit;

public interface RateLimiter {
    RateLimitDecision tryConsume(RateLimitPolicy policy, ClientAddress client);
}
