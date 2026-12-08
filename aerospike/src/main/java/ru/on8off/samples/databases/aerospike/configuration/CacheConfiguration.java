package ru.on8off.samples.databases.aerospike.configuration;

import com.aerospike.client.IAerospikeClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.cache.autoconfigure.CacheProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.on8off.samples.databases.aerospike.cache.AerospikeSpringCache;

import java.util.List;

@Configuration
@EnableCaching
@EnableConfigurationProperties({CustomCacheProperties.class, CacheProperties.class})
public class CacheConfiguration {

    @Bean
    public CacheManager cacheManager(
            @Value("${spring.data.aerospike.namespace}") String namespace,
            @Value("${spring.application.name}") String applicationSetPrefix,
            IAerospikeClient aerospikeClient,
            CacheProperties cacheProperties,
            CustomCacheProperties customCacheProperties) {

        List<AerospikeSpringCache> caches = cacheProperties.getCacheNames().stream()
                .map(name -> new AerospikeSpringCache(
                        namespace,
                        applicationSetPrefix,
                        name,
                        aerospikeClient,
                        customCacheProperties.getTtlSeconds(name)
                ))
                .toList();

        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(caches);
        return cacheManager;
    }

}
