package ru.on8off.samples.databases.redis.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "spring.cache")
@Configuration
public class CustomCacheProperties {
    private Map<String, Duration> cachesTtls = new HashMap<>();
}
