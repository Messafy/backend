package com.luispiquinrey.backend.share.ratelimit;

public class CheckRateLimit {

    private final RateLimitRules rules;
    private final RateLimiter rateLimiter;

    public CheckRateLimit(RateLimitRules rules, RateLimiter rateLimiter) {
        this.rules = rules;
        this.rateLimiter = rateLimiter;
    }

    public RateLimitDecision check(String path, ClientAddress client) {
        return rateLimiter.tryConsume(rules.policyFor(path), client);
    }
}
