package ru.on8off.samples.databases.redis.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties(prefix = "spring.cache")
public record CustomCacheProperties(
        Map<String, Duration> cachesTtls
) {
    public CustomCacheProperties {
        cachesTtls = (cachesTtls == null) ? Map.of() : Map.copyOf(cachesTtls);
    }
}
