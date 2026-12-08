package com.luispiquinrey.backend.share.ratelimit.infrastructure;

import com.luispiquinrey.backend.share.ratelimit.CheckRateLimit;
import com.luispiquinrey.backend.share.ratelimit.RateLimiter;
import com.luispiquinrey.backend.share.ratelimit.RateLimitPolicy;
import com.luispiquinrey.backend.share.ratelimit.RateLimitRule;
import com.luispiquinrey.backend.share.ratelimit.RateLimitRules;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import java.util.List;

@Configuration
@ConditionalOnBooleanProperty(name = "app.rate-limit.enabled", matchIfMissing = true)
@EnableConfigurationProperties(RateLimitProperties.class)
public class RateLimitConfig {

    static final String AUTHENTICATION_PATH_PREFIX = "/v1/auth/";
    static final int FILTER_ORDER = Ordered.HIGHEST_PRECEDENCE + 100;

    @Bean
    RateLimitRules rateLimitRules(RateLimitProperties properties) {
        RateLimitPolicy authentication = policy("authentication", properties.authentication());
        RateLimitPolicy application = policy("application", properties.application());
        return new RateLimitRules(List.of(new RateLimitRule(AUTHENTICATION_PATH_PREFIX, authentication)), application);
    }

    @Bean
    RateLimiter rateLimiter(RateLimitRules rules, RateLimitProperties properties) {
        return new Bucket4jRateLimiter(rules.longestWindow(), properties.maximumClients());
    }

    @Bean
    CheckRateLimit checkRateLimit(RateLimitRules rules, RateLimiter rateLimiter) {
        return new CheckRateLimit(rules, rateLimiter);
    }

    @Bean
    FilterRegistrationBean<RateLimitFilter> rateLimitFilter(CheckRateLimit checkRateLimit) {
        FilterRegistrationBean<RateLimitFilter> registration =
                new FilterRegistrationBean<>(new RateLimitFilter(checkRateLimit));
        registration.setOrder(FILTER_ORDER);
        return registration;
    }

    private static RateLimitPolicy policy(String name, RateLimitProperties.Policy policy) {
        return new RateLimitPolicy(name, policy.capacity(), policy.window());
    }
}
