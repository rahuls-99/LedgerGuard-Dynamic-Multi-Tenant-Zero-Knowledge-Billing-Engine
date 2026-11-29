package com.ledgerguard.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitBucketConfig {

    private final int readLimitPerMinute;
    private final int writeLimitPerMinute;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimitBucketConfig(
            @Value("${ledgerguard.ratelimit.read-per-minute:300}") int readLimitPerMinute,
            @Value("${ledgerguard.ratelimit.write-per-minute:100}") int writeLimitPerMinute) {
        this.readLimitPerMinute = readLimitPerMinute;
        this.writeLimitPerMinute = writeLimitPerMinute;
    }

    public Bucket resolveReadBucket(String key) {
        return buckets.computeIfAbsent("READ:" + key, k -> newMinuteBucket(readLimitPerMinute));
    }

    public Bucket resolveWriteBucket(String key) {
        return buckets.computeIfAbsent("WRITE:" + key, k -> newMinuteBucket(writeLimitPerMinute));
    }

    private Bucket newMinuteBucket(int capacityPerMinute) {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacityPerMinute)
                .refillGreedy(capacityPerMinute, Duration.ofMinutes(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }
}