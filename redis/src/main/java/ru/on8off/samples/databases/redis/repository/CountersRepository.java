package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Keys pattern: {applicationPrefix}:counters:{counterId}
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

    public Long get(String counterId){
        String key = getKeyFor(counterId);
        String rawValue = redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(rawValue).map(Long::parseLong).orElse(0L);
    }

    public Long increment(String counterId, long delta) {
        return increment(counterId, delta, null);
    }

    public Long increment(String counterId, long delta, Integer ttlSec) {
        String key = getKeyFor(counterId);
        Duration ttl = getTtl(ttlSec);
        Long count = redisTemplate.opsForValue().increment(key, delta);
        if (ttl == null) {
            redisTemplate.persist(key);
        } else {
            redisTemplate.expire(key, ttl);
        }
        return count;
    }

    public void delete(String counterId){
        String key = getKeyFor(counterId);
        redisTemplate.delete(key);
    }

    public Duration getExpire(String counterId){
        String key = getKeyFor(counterId);
        Long expireAt =redisTemplate.getExpire(key);
        return expireAt == null || expireAt < 1 ? null : Duration.ofSeconds(expireAt);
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
