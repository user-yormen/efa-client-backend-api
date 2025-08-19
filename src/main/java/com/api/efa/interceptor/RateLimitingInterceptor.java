package com.api.efa.interceptor;

import com.api.efa.config.RateLimitingConfig;
import com.api.efa.exception.RateLimitExceededException;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitingInterceptor implements HandlerInterceptor {

    private final RateLimitingConfig rateLimitingConfig;

    public RateLimitingInterceptor(RateLimitingConfig rateLimitingConfig) {
        this.rateLimitingConfig = rateLimitingConfig;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        String apiKey = request.getHeader("X-API-KEY") != null ? request.getHeader("X-API-KEY") : "default";
                //request.getHeader("X-API-KEY") != null ? request.getHeader("X-API-KEY") ? "default";

        Bucket bucket = rateLimitingConfig.resolveBucket(apiKey);

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (!probe.isConsumed()) {
            long waitTime = probe.getNanosToWaitForRefill() / 1_000_000;
            throw new RateLimitExceededException(
                    "Rate limit exceeded. Try again in " + waitTime + "ms",
                    waitTime
            );
        }

        response.addHeader("X-Rate-Limit-Remaining",
                String.valueOf(probe.getRemainingTokens()));
        return true;
    }
}