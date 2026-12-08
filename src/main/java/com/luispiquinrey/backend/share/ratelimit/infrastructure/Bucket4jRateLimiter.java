package com.luispiquinrey.backend.share.ratelimit.infrastructure;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.luispiquinrey.backend.share.ratelimit.RateLimiter;
import com.luispiquinrey.backend.share.ratelimit.ClientAddress;
import com.luispiquinrey.backend.share.ratelimit.RateLimitDecision;
import com.luispiquinrey.backend.share.ratelimit.RateLimitPolicy;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;

import java.time.Duration;

public class Bucket4jRateLimiter implements RateLimiter {

    private final Cache<BucketKey, Bucket> buckets;

    public Bucket4jRateLimiter(Duration idleExpiry, long maximumClients) {
        this.buckets = Caffeine.newBuilder()
                .expireAfterAccess(idleExpiry)
                .maximumSize(maximumClients)
                .build();
    }

    @Override
    public RateLimitDecision tryConsume(RateLimitPolicy policy, ClientAddress client) {
        Bucket bucket = buckets.get(new BucketKey(policy.name(), client.value()), key -> newBucket(policy));
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            return RateLimitDecision.allow();
        }
        return RateLimitDecision.reject(Duration.ofNanos(probe.getNanosToWaitForRefill()));
    }

    private static Bucket newBucket(RateLimitPolicy policy) {
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(policy.capacity()).refillGreedy(policy.capacity(), policy.window()))
                .build();
    }

    private record BucketKey(String policy, String client) {
    }
}
