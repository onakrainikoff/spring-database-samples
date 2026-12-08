package ru.on8off.samples.databases.memcached.configuration;

import jakarta.annotation.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;


@ConfigurationProperties(prefix = "memcached")
public record MemcachedProperties(
        String servers,
        @Nullable Integer poolSize,
        @Nullable Duration connectTimeout,
        @Nullable Duration opTimeout
) {

    public MemcachedProperties {
        if (servers == null || servers.isBlank()) {
            throw new IllegalArgumentException("Param 'memcached.servers' must not be blank");
        }
        if (poolSize == null) {
            poolSize = 5;
        }
        if (connectTimeout == null) {
            connectTimeout = Duration.ofMillis(1000);
        }
        if (opTimeout == null) {
            opTimeout = Duration.ofMillis(500);
        }
    }
}