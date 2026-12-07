package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Objects;


/**
 * Keys pattern: {applicationPrefix}:key-values:{repositoryName}:{entityId}
 * Examples:
 *  example-application:key-values:user-session-id123456789
 *  example-application:key-values:settings-prod
 *
 */
@Getter
public class KeyValuesRepository <T> {
    private final String applicationPrefix;
    private static final String repositoryPrefix = "key-values";
    private final String repositoryName;
    private final String keyPrefix;
    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;
    private final Class<T> clazz;
    private final ParameterizedTypeReference<T> typeReference;

    public KeyValuesRepository(
            String applicationPrefix,
            String repositoryName,
            StringRedisTemplate redisTemplate,
            Class<T> clazz
    ) {
        this.applicationPrefix = applicationPrefix;
        this.repositoryName = repositoryName;
        this.keyPrefix = "%s:%s:".formatted(applicationPrefix, repositoryPrefix) + "%s";
        this.redisTemplate = redisTemplate;
        this.jsonMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        this.clazz = clazz;
        this.typeReference = null;
    }


    public KeyValuesRepository(
            String applicationPrefix,
            String repositoryName,
            StringRedisTemplate redisTemplate,
            ParameterizedTypeReference<T> typeReference
    ) {
        this.applicationPrefix = applicationPrefix;
        this.repositoryName = repositoryName;
        this.keyPrefix = "%s:%s:%s".formatted(applicationPrefix, repositoryPrefix, repositoryName) + "%s";
        this.redisTemplate = redisTemplate;
        this.jsonMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        this.clazz = null;
        this.typeReference = typeReference;
    }


    public T get(String entityId){
        String key = getKeyFor(entityId);
        String value =  redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return jsonToObject(value);
    }



    public void put(String entityId, T entity) {
        put(entityId, entity, null);
    }

    public void put(String entityId, T entity, Integer ttlSec) {
        String key = getKeyFor(entityId);
        Duration ttl = getTtl(ttlSec);
        if(ttl == null) {
            redisTemplate.opsForValue().set(key, objectToJson(entity));
        } else {
            redisTemplate.opsForValue().set(key, objectToJson(entity), ttl);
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

    private T jsonToObject(String value) {
        if (clazz != null) {
            return jsonMapper.readValue(value, clazz);
        } else {
            JavaType javaType = jsonMapper.getTypeFactory().constructType(typeReference.getType());
            return jsonMapper.readValue(value, javaType);
        }
    }

    private String objectToJson(T value) {
        return jsonMapper.writeValueAsString(value);
    }

}
