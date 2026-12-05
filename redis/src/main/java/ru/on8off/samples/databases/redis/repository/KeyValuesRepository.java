package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Objects;


/**
 * Keys pattern: {applicationPrefix}:key-values:{entityId}
 * Examples:
 *  example-application:key-values:user-session-id123456789
 *  example-application:key-values:settings-prod
 *
 */
@Component
@Getter
public class KeyValuesRepository {
    private final String applicationPrefix;
    private static final String repositoryPrefix = "key-values";
    private final String keyPrefix;
    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public KeyValuesRepository(
            @Value("${spring.application.name}") String applicationPrefix,
            StringRedisTemplate redisTemplate
    ) {
        this.applicationPrefix = applicationPrefix;
        this.keyPrefix = "%s:%s:".formatted(applicationPrefix, repositoryPrefix) + "%s";
        this.redisTemplate = redisTemplate;
        this.jsonMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }


    public <T> T get(String entityId, Class<T> clazz){
        String key = getKeyFor(entityId);
        String value =  redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return jsonMapper.readValue(value, clazz);
    }


    public <T> T get(String entityId, ParameterizedTypeReference<T> typeReference) {
        String key = getKeyFor(entityId);
        String value =  redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        JavaType javaType = jsonMapper.getTypeFactory().constructType(typeReference.getType());
        return jsonMapper.readValue(value, javaType);
    }


    public void put(String entityId, Object entity) {
        put(entityId, entity, null);
    }

    public void put(String entityId, Object entity, Integer ttlSec) {
        String key = getKeyFor(entityId);
        Duration ttl = getTtl(ttlSec);
        String value = jsonMapper.writeValueAsString(entity);
        if(ttl == null) {
            redisTemplate.opsForValue().set(key, value);
        } else {
            redisTemplate.opsForValue().set(key, value, ttl);
        }
    }

    public void delete(String entityId){
        String key = getKeyFor(entityId);
        redisTemplate.delete(key);
    }

    public Duration getExpire(String entityId){
        String key = getKeyFor(entityId);
        Long expireAt =redisTemplate.getExpire(key);
        return expireAt == null || expireAt < 1 ? null : Duration.ofSeconds(expireAt);
    }

    private String getKeyFor(String entityId) {
        Objects.requireNonNull(entityId, "Param 'entityId' must not be null");
        return keyPrefix.formatted(entityId);
    }

    private Duration getTtl(Integer ttlSec) {
        if (ttlSec == null || ttlSec < 1 ) {
            return null;
        } else {
            return Duration.ofSeconds(ttlSec);
        }
    }

}
