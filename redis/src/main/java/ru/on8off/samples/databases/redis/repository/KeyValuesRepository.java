package ru.on8off.samples.databases.redis.repository;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

import java.time.Duration;
import java.util.Objects;


/**
 * Keys pattern: {applicationPrefix}:key-values:{entityPrefix}:{entityId}
 * Examples:
 *  example-application:key-values:user-session:id123456789
 *  example-application:key-values:settings:prod
 *
 */
@Getter
public class KeyValuesRepository<T> {
    private final String applicationPrefix;
    private static final String repositoryPrefix = "key-values";
    private final String entityPrefix;
    private final String keyPrefix;
    private final RedisTemplate<String, T> redisTemplate;

    public KeyValuesRepository(String applicationPrefix, String entityPrefix, RedisConnectionFactory connectionFactory) {
        this.applicationPrefix = applicationPrefix;
        this.entityPrefix = entityPrefix;
        this.keyPrefix = "%s:%s:%s:".formatted(applicationPrefix, repositoryPrefix, entityPrefix) + "%s";
        redisTemplate = dafautlRedisTemplate(connectionFactory);
    }

    public KeyValuesRepository(String applicationPrefix, String entityPrefix, RedisTemplate<String, T> redisTemplate) {
        this.applicationPrefix = applicationPrefix;
        this.entityPrefix = entityPrefix;
        this.keyPrefix = "%s:%s:%s:".formatted(applicationPrefix, repositoryPrefix, entityPrefix) + "%s";
        this.redisTemplate = redisTemplate;
    }


    public T get(String entityId){
        String key = getKeyFor(entityId);
        return redisTemplate.opsForValue().get(key);
    }


    public void put(String entityId, T entity, Integer ttlSec) {
        String key = getKeyFor(entityId);
        Duration ttl = getTtl(ttlSec);
        if(ttl == null) {
            redisTemplate.opsForValue().set(key, entity);
        } else {
            redisTemplate.opsForValue().set(key, entity, ttl);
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

    private ObjectMapper defaultEntityObjectMapper() {
        PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType(Object.class)
                .build();
        return JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .activateDefaultTyping(
                        typeValidator,
                        DefaultTyping.NON_FINAL,
                        JsonTypeInfo.As.PROPERTY
                )
                .build();
    }



    private RedisTemplate<String, T> dafautlRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, T> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        PolymorphicTypeValidator typeValidator = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType(Object.class)
                .build();
        GenericJacksonJsonRedisSerializer jsonSerializer = GenericJacksonJsonRedisSerializer.builder()
                .enableDefaultTyping(typeValidator)
                .customize(mapperBuilder -> mapperBuilder
                        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                )
                .build();
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.afterPropertiesSet();
        return template;
    }


}
