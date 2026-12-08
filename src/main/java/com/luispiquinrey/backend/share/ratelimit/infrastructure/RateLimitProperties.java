package com.luispiquinrey.backend.share.ratelimit.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.rate-limit")
public record RateLimitProperties(long maximumClients, Policy authentication, Policy application) {

    public record Policy(long capacity, Duration window) {
    }
}
