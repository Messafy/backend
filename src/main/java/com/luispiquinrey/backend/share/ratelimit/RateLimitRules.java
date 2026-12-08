package com.luispiquinrey.backend.share.ratelimit;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

@ValueObject
public record RateLimitRules(List<RateLimitRule> rules, RateLimitPolicy fallback) {

    public RateLimitRules {
        if (rules == null) {
            throw new IllegalArgumentException("rate limit rules cannot be null");
        }
        if (fallback == null) {
            throw new IllegalArgumentException("rate limit rules require a fallback policy");
        }
        rules = List.copyOf(rules);
    }

    public RateLimitPolicy policyFor(String path) {
        return rules.stream()
                .filter(rule -> rule.appliesTo(path))
                .map(RateLimitRule::policy)
                .findFirst()
                .orElse(fallback);
    }

    public Duration longestWindow() {
        return Stream.concat(rules.stream().map(RateLimitRule::policy), Stream.of(fallback))
                .map(RateLimitPolicy::window)
                .max(Duration::compareTo)
                .orElseThrow();
    }
}
