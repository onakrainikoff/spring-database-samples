package ru.on8off.samples.databases.redis.configuration;

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
@EnableConfigurationProperties({CustomCacheProperties.class})
public class CacheConfiguration {

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer(
            CustomCacheProperties customCacheProperties
    ) {
        return builder -> {
            RedisCacheConfiguration defaultConfig = builder.cacheDefaults();
            Map<String, RedisCacheConfiguration> customCacheConfigs = new HashMap<>();
            customCacheProperties.cachesTtls().forEach((cacheName, ttl) ->
                    customCacheConfigs.put(cacheName, defaultConfig.entryTtl(ttl))
            );
            builder.withInitialCacheConfigurations(customCacheConfigs);
        };
    }

}
