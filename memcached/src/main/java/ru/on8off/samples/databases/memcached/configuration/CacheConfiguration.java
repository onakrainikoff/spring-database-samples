package ru.on8off.samples.databases.memcached.configuration;

import net.rubyeye.xmemcached.MemcachedClient;
import org.springframework.boot.cache.autoconfigure.CacheProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.on8off.samples.databases.memcached.cache.MemcachedSpringCache;

import java.util.List;

@Configuration
@EnableCaching
@EnableConfigurationProperties({CustomCacheProperties.class, CacheProperties.class})
public class CacheConfiguration {

    @Bean
    public CacheManager cacheManager(
            MemcachedClient memcachedClient,
            CacheProperties cacheProperties,
            CustomCacheProperties customCacheProperties) {

        List<MemcachedSpringCache> caches = cacheProperties.getCacheNames().stream()
                .map(name -> new MemcachedSpringCache(
                        customCacheProperties.keyPrefix(),
                        name,
                        memcachedClient,
                        customCacheProperties.getTtlSeconds(name)
                ))
                .toList();

        SimpleCacheManager cacheManager = new SimpleCacheManager();
        cacheManager.setCaches(caches);
        return cacheManager;
    }

}
