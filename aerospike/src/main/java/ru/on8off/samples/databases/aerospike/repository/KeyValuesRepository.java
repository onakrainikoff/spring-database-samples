package ru.on8off.samples.databases.aerospike.repository;

import com.aerospike.client.*;
import com.aerospike.client.Record;
import com.aerospike.client.policy.GenerationPolicy;
import com.aerospike.client.policy.Policy;
import com.aerospike.client.policy.RecordExistsAction;
import com.aerospike.client.policy.WritePolicy;
import lombok.Getter;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleValueWrapper;
import org.springframework.dao.OptimisticLockingFailureException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Function;


/**
 * Set name pattern: {applicationSetPrefix}__{setName}
 * Examples:
 *  example-application__settings
 */
@Getter
public class KeyValuesRepository<T> {
    private final String namespace;
    private final String applicationSetPrefix;
    private final String setName;
    private final IAerospikeClient aerospikeClient;
    private final Policy keyValuesReadPolicy;
    private final WritePolicy keyValuesWritePolicy;

    private final JsonMapper objectMapper;
    private final JavaType targetType;
    private static final String DATA_BIN = "data";
    private static final String NULL_FLAG_BIN = "is_null";

    public KeyValuesRepository(
            String namespace,
            String applicationSetPrefix,
            String setName,
            IAerospikeClient aerospikeClient,
            Class<T> clazz
    ) {
        this.namespace = namespace;
        this.applicationSetPrefix = applicationSetPrefix;
        this.setName = "%s__%s:".formatted(applicationSetPrefix, setName);
        this.aerospikeClient = aerospikeClient;

        this.keyValuesReadPolicy = new Policy(aerospikeClient.getReadPolicyDefault());
        keyValuesReadPolicy.totalTimeout = 100;
        this.keyValuesWritePolicy = new WritePolicy(aerospikeClient.getWritePolicyDefault());
        keyValuesWritePolicy.totalTimeout = 500;

        this.objectMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        this.targetType = objectMapper.getTypeFactory().constructType(clazz);
    }


    public KeyValuesRepository(
            String namespace,
            String applicationSetPrefix,
            String setName,
            IAerospikeClient aerospikeClient,
            TypeReference<T> typeReference
    ) {
        this.namespace = namespace;
        this.applicationSetPrefix = applicationSetPrefix;
        this.setName = "%s__%s:".formatted(applicationSetPrefix, setName);
        this.aerospikeClient = aerospikeClient;

        this.keyValuesReadPolicy = new Policy(aerospikeClient.getReadPolicyDefault());
        keyValuesReadPolicy.totalTimeout = 100;
        this.keyValuesWritePolicy = new WritePolicy(aerospikeClient.getWritePolicyDefault());
        keyValuesWritePolicy.totalTimeout = 500;

        this.objectMapper = JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        this.targetType = objectMapper.getTypeFactory().constructType(typeReference);
    }


    public T get(String id){
        Key key = getKeyFor(id);
        Record record = aerospikeClient.get(keyValuesReadPolicy, key, NULL_FLAG_BIN, DATA_BIN);
        if (record == null || record.getBoolean(NULL_FLAG_BIN)) {
            return null;
        }
        Object rawData = record.getValue(DATA_BIN);
        if (rawData == null) {
            return null;
        }
        return objectMapper.convertValue(rawData, targetType);
    }

    public Cache.ValueWrapper getWrappedValue(String id) {
        Key key = getKeyFor(id);
        Record record = aerospikeClient.get(keyValuesReadPolicy, key, NULL_FLAG_BIN, DATA_BIN);
        if (record == null) {
            return null;
        } else if (record.getBoolean(NULL_FLAG_BIN)) {
            return new SimpleValueWrapper(null);
        } else {
            Object rawData = record.getValue(DATA_BIN);
            if (rawData == null) {
                return new SimpleValueWrapper(null);
            }
            return new SimpleValueWrapper(objectMapper.convertValue(rawData, targetType));
        }

    }


    public void put(String id, T entity) {
        put(id, entity, 0);
    }

    /**
     * @param entity: may be null
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public void put(String id, T entity, int ttlSec) {
        Key key = getKeyFor(id);
        WritePolicy wp = new WritePolicy(keyValuesWritePolicy);
        wp.expiration = ttlSec;
        if (entity == null) {
            aerospikeClient.put(wp, key, new Bin(NULL_FLAG_BIN, true), Bin.asNull(DATA_BIN));
        } else {
            Object serialized = objectMapper.convertValue(entity, Object.class);
            aerospikeClient.put(wp, key, new Bin(DATA_BIN, Value.get(serialized)), Bin.asNull(NULL_FLAG_BIN));
        }
    }

    /**
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public T update(String id, Function<T, T> updater, int ttlSec, Duration timeout) {
        Key key = getKeyFor(id);
        if (timeout == null || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("Param 'timeout' must be positive");
        }
        final long retryDelay = Duration.ofMillis(10).toMillis();
        final long deadline = System.currentTimeMillis() + timeout.toMillis();
        int attempt = 0;
        while (true){
            attempt++;

            Record record = aerospikeClient.get(keyValuesReadPolicy, key, NULL_FLAG_BIN, DATA_BIN);
            WritePolicy wp = new WritePolicy(keyValuesWritePolicy);
            wp.expiration = ttlSec;

            T currentEntity;
            if (record == null) {
                currentEntity = null;
                wp.recordExistsAction = RecordExistsAction.CREATE_ONLY;
                wp.generationPolicy = GenerationPolicy.NONE;
            } else if (record.getBoolean(NULL_FLAG_BIN) || record.getValue(DATA_BIN) == null) {
                currentEntity = null;
                wp.generationPolicy = GenerationPolicy.EXPECT_GEN_EQUAL;
                wp.generation = record.generation;
                wp.recordExistsAction = RecordExistsAction.UPDATE;
            } else {
                currentEntity = objectMapper.convertValue(record.getValue(DATA_BIN), targetType);
                wp.generationPolicy = GenerationPolicy.EXPECT_GEN_EQUAL;
                wp.generation = record.generation;
                wp.recordExistsAction = RecordExistsAction.UPDATE;
            }
            T updatedEntity = updater.apply(currentEntity);
            try {
                if (updatedEntity == null) {
                    aerospikeClient.put(wp, key, new Bin(NULL_FLAG_BIN, true), Bin.asNull(DATA_BIN));
                } else {
                    Object serialized = objectMapper.convertValue(updatedEntity, Object.class);
                    aerospikeClient.put(wp, key, new Bin(DATA_BIN, Value.get(serialized)), Bin.asNull(NULL_FLAG_BIN));
                }
                return updatedEntity;
            } catch (AerospikeException e) {
                int code = e.getResultCode();
                if (code != ResultCode.GENERATION_ERROR && code != ResultCode.KEY_EXISTS_ERROR) {
                    throw e;
                }
            }
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0) {
                throw new OptimisticLockingFailureException(String.format("Failed to atomically update key '%s' within %d ms (%d attempts)", key, timeout.toMillis(), attempt));
            }
            try {
                Thread.sleep(Math.min(retryDelay, remaining));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new OptimisticLockingFailureException("Interrupted while waiting to retry Aerospike optimistic lock", e);
            }
        }
    }

    public void delete(String id){
        Key key = getKeyFor(id);
        aerospikeClient.delete(keyValuesWritePolicy, key);
    }

    public void deleteAll() {
        aerospikeClient.truncate(null, namespace, setName, null);
    }

    public Duration getExpire(String id){
        Key key = getKeyFor(id);
        Record record = aerospikeClient.getHeader(keyValuesReadPolicy, key);
        if (record == null || record.getTimeToLive() <= 0) {
            return null;
        }
        return Duration.ofSeconds(record.getTimeToLive());
    }

    public boolean isExists(String id) {
        Key key = getKeyFor(id);
        return aerospikeClient.exists(keyValuesReadPolicy, key);
    }

    private Key getKeyFor(String id) {
        Objects.requireNonNull(id, "Param 'id' must not be null");
        return new Key(namespace, setName, id);
    }

    private Duration getTtl(Integer ttlSec) {
        if (ttlSec == null || ttlSec < 1 ) {
            return null;
        } else {
            return Duration.ofSeconds(ttlSec);
        }
    }

}
