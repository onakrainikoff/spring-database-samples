package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;


/**
 * Keys pattern: {applicationPrefix}:key-values:{repositoryName}:{id}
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
    private final JavaType targetType;
    private static final String NULL_VALUE = "__NULL__";

    public KeyValuesRepository(
            String applicationPrefix,
            String repositoryName,
            StringRedisTemplate redisTemplate,
            Class<T> clazz
    ) {
        this.applicationPrefix = applicationPrefix;
        this.repositoryName = repositoryName;
        this.keyPrefix = "%s:%s:%s".formatted(applicationPrefix, repositoryPrefix, repositoryName) + "%s";
        this.redisTemplate = redisTemplate;
        this.jsonMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        this.targetType = jsonMapper.getTypeFactory().constructType(clazz);
    }


    public KeyValuesRepository(
            String applicationPrefix,
            String repositoryName,
            StringRedisTemplate redisTemplate,
            TypeReference<T> typeReference
    ) {
        this.applicationPrefix = applicationPrefix;
        this.repositoryName = repositoryName;
        this.keyPrefix = "%s:%s:%s".formatted(applicationPrefix, repositoryPrefix, repositoryName) + "%s";
        this.redisTemplate = redisTemplate;
        this.jsonMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        this.targetType = jsonMapper.getTypeFactory().constructType(typeReference);
    }


    public T get(String id){
        String key = getKeyFor(id);
        String value =  redisTemplate.opsForValue().get(key);
        if (value == null) {
            return null;
        }
        return jsonToObject(value);
    }



    public void put(String id, T entity) {
        put(id, entity, null);
    }

    /**
     * @param entity: may be null
     * @param ttlSec: null or < 1 = infinity
     */
    public void put(String id, T entity, Integer ttlSec) {
        String key = getKeyFor(id);
        Duration ttl = getTtl(ttlSec);
        if(ttl == null) {
            redisTemplate.opsForValue().set(key, objectToJson(entity));
        } else {
            redisTemplate.opsForValue().set(key, objectToJson(entity), ttl);
        }
    }

    public T update(String id, Function<T,T> updateSupplier, Integer ttlSec, Duration timeout) {
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("Param 'timeout' must be positive");
        }
        String key = getKeyFor(id);
        Duration ttl = getTtl(ttlSec);
        final long retryDelay = Duration.ofMillis(25).toMillis();
        final long deadline = System.currentTimeMillis() + timeout.toMillis();

        return redisTemplate.execute(new SessionCallback<T>() {
            @Override
            @SuppressWarnings("unchecked")
            public T execute(RedisOperations operations) throws DataAccessException {
                int attempt = 0;
                while (true) {
                    attempt++;

                    operations.watch(key);
                    String rawValue = (String) operations.opsForValue().get(key);
                    T current = (rawValue != null) ? jsonToObject(rawValue) : null;
                    T updated = updateSupplier.apply(current);
                    operations.multi();
                    if(ttl == null) {
                        operations.opsForValue().set(key, objectToJson(updated));
                    } else {
                        operations.opsForValue().set(key, objectToJson(updated), ttl);
                    }
                    List<Object> execResult = operations.exec();
                    if (execResult != null && !execResult.isEmpty()) {
                        return updated;
                    }

                    long remaining = deadline - System.currentTimeMillis();
                    if (remaining <= 0) {
                        throw new OptimisticLockingFailureException(String.format("Failed to atomically update key '%s' within %d ms (%d attempts)", key, timeout.toMillis(), attempt));
                    }
                    try {
                        Thread.sleep(Math.min(retryDelay, remaining));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new OptimisticLockingFailureException("Interrupted while waiting to retry Redis optimistic lock", e);
                    }
                }
            }
        });
    }

    public void delete(String id){
        String key = getKeyFor(id);
        redisTemplate.delete(key);
    }

    public Duration getExpire(String id){
        String key = getKeyFor(id);
        Long expireAt = redisTemplate.getExpire(key);
        return expireAt == null || expireAt < 1 ? null : Duration.ofSeconds(expireAt);
    }

    public boolean isExists(String id) {
        String key = getKeyFor(id);
        return redisTemplate.hasKey(key);
    }

    private String getKeyFor(String id) {
        Objects.requireNonNull(id, "Param 'id' must not be null");
        return keyPrefix.formatted(id);
    }

    private Duration getTtl(Integer ttlSec) {
        if (ttlSec == null || ttlSec < 1 ) {
            return null;
        } else {
            return Duration.ofSeconds(ttlSec);
        }
    }

    private T jsonToObject(String value) {
        if (value == null || NULL_VALUE.equals(value)) {
            return null;
        }
        return jsonMapper.readValue(value, this.targetType);
    }

    private String objectToJson(T value) {
        if (value == null) {
            return NULL_VALUE;
        }
        return jsonMapper.writeValueAsString(value);
    }

}
