package com.api.efa.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class RateLimitingConfig {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public Bucket resolveBucket(String apiKey) {
        try {
            return buckets.computeIfAbsent(apiKey, key -> {
                // 10 requests per minute
                Bandwidth limit = Bandwidth.classic(30,
                        Refill.intervally(30, Duration.ofMinutes(1)));
                return Bucket.builder().addLimit(limit).build();
            });
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
