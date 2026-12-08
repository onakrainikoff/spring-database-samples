package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Keys pattern: {applicationPrefix}:counters:{id}
 * Examples:
 *  example-application:counters:user-sessions-count
 *  example-application:counters:user-session-id123456789
 *
 */
@Component
@Getter
public class CountersRepository {
    private final String applicationPrefix;
    private static final String repositoryPrefix = "counters";
    private final String keyPrefix;
    private final StringRedisTemplate redisTemplate;

    public CountersRepository(
            @Value("${spring.application.name}") String applicationPrefix,
            StringRedisTemplate redisTemplate
    ) {
        this.applicationPrefix = applicationPrefix;
        this.keyPrefix = "%s:%s:".formatted(applicationPrefix, repositoryPrefix) + "%s";
        this.redisTemplate = redisTemplate;
    }

    public Long get(String id){
        String key = getKeyFor(id);
        String rawValue = redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(rawValue).map(Long::parseLong).orElse(0L);
    }

    /**
     * @param ttlSec: null or < 1 = infinity
     */
    public Long increment(String id, Integer ttlSec) {
        return addAndGet(id, 1L, ttlSec);
    }

    /**
     * @param ttlSec: null or < 1 = infinity
     */
    public long decrement(String id, Integer ttlSec) {
        return addAndGet(id, -1L, ttlSec);
    }

    /**
     * @param ttlSec: null or < 1 = infinity
     */
    public Long addAndGet(String id, long delta, Integer ttlSec) {
        String key = getKeyFor(id);
        Duration ttl = getTtl(ttlSec);
        Long count = redisTemplate.opsForValue().increment(key, delta);
        if (ttl == null) {
            redisTemplate.persist(key);
        } else {
            redisTemplate.expire(key, ttl);
        }
        return count;
    }

    /**
     * @param ttlSec: null or < 1 = infinity
     */
    public void set(String id, long value, Integer ttlSec) {
        String key = getKeyFor(id);
        Duration ttl = getTtl(ttlSec);
        if(ttl == null) {
            redisTemplate.opsForValue().set(key, String.valueOf(value));
        } else {
            redisTemplate.opsForValue().set(key, String.valueOf(value), ttl);
        }
    }

    /**
     * @param ttlSec: null or < 1 = infinity
     */
    public void reset(String id, Integer ttlSec){
        set(id, 0L, ttlSec);
    }

    public void delete(String id){
        String key = getKeyFor(id);
        redisTemplate.delete(key);
    }

    public Duration getExpire(String id){
        String key = getKeyFor(id);
        Long expireAt =redisTemplate.getExpire(key);
        return expireAt == null || expireAt < 1 ? null : Duration.ofSeconds(expireAt);
    }

    public boolean isExists(String id) {
        String key = getKeyFor(id);
        return redisTemplate.hasKey(key);
    }

    private String getKeyFor(String counterId) {
        Objects.requireNonNull(counterId, "Param 'counterId' must not be null");
        return keyPrefix.formatted(counterId);
    }

    private Duration getTtl(Integer ttlSec) {
        if (ttlSec == null || ttlSec < 1 ) {
            return null;
        } else {
            return Duration.ofSeconds(ttlSec);
        }
    }

}
