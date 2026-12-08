package ru.on8off.samples.databases.memcached.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties(prefix = "spring.cache")
public record CustomCacheProperties(
        Duration defaultTtl,
        Map<String, Duration> cachesTtls,
        String keyPrefix
) {
    public CustomCacheProperties {
        if (defaultTtl == null) {
            defaultTtl = Duration.ofMinutes(15);
        }
        cachesTtls = (cachesTtls == null) ? Map.of() : Map.copyOf(cachesTtls);
    }

    public int getTtlSeconds(String cacheName) {
        Duration ttl = cachesTtls.getOrDefault(cacheName, defaultTtl);
        return (int) ttl.toSeconds();
    }
}