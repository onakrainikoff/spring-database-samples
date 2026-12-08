package ru.on8off.samples.databases.memcached.repository;

import lombok.extern.slf4j.Slf4j;
import net.rubyeye.xmemcached.MemcachedClient;
import net.rubyeye.xmemcached.exception.MemcachedException;
import net.rubyeye.xmemcached.transcoders.CachedData;
import net.rubyeye.xmemcached.transcoders.CompressionMode;
import net.rubyeye.xmemcached.transcoders.Transcoder;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleValueWrapper;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

/**
 * Keys pattern: {applicationPrefix}:key-values:{repositoryName}:{id} or {applicationPrefix}:{repositoryType}:{repositoryName}:{id}
 * Examples:
 *  example-application:key-values:user-session-id123456789
 *  example-application:key-values:settings-prod
 *
 */
@Slf4j
public class KeyValuesRepository<T> {
    private final String applicationPrefix;
    private String repositoryPrefix = "key-values";
    private final String repositoryName;
    private static final int MAX_SIZE_BYTES = 1_048_576 - 64;
    private final MemcachedClient memcachedClient;
    private final String keyPrefix;

    record NullValueType() implements Serializable {}
    private final NullValueType nullValue = new NullValueType();

    public KeyValuesRepository(
            String applicationPrefix,
            String repositoryName,
            MemcachedClient memcachedClient
    ) {
        this.applicationPrefix = applicationPrefix;
        this.repositoryName = repositoryName;
        this.memcachedClient = memcachedClient;
        this.keyPrefix = "%s:%s:%s:".formatted(applicationPrefix, repositoryPrefix, repositoryName) + "%s";
    }

    public KeyValuesRepository(
            String applicationPrefix,
            String repositoryPrefix,
            String repositoryName,
            MemcachedClient memcachedClient
    ) {
        this.applicationPrefix = applicationPrefix;
        this.repositoryPrefix = repositoryPrefix;
        this.repositoryName = repositoryName;
        this.memcachedClient = memcachedClient;
        this.keyPrefix = "%s:%s:%s:".formatted(applicationPrefix, repositoryPrefix, repositoryName) + "%s";
    }

    public T get(String id) {
        String key = getKeyFor(id);
        try {
            Object value = memcachedClient.get(key);
            if(value == null || value instanceof NullValueType) {
                return null;
            } else {
                return (T) value;
            }
        }  catch (Exception e) {
            log.error("Error on get id={}, key={}", id, key, e);
            return null;
        }
    }

    public Cache.ValueWrapper getWrappedValue(String id) {
        String key = getKeyFor(id);
        try {
            Object value = memcachedClient.get(key);
            if (value == null) {
                return null;
            } else if (value instanceof NullValueType) {
                return new SimpleValueWrapper(null);
            } else {
                return new SimpleValueWrapper(value);
            }
        }  catch (Exception e) {
            log.error("Error on get id={}, key={}", id, key, e);
            return null;
        }
    }

    public void put(String id, Object value, int ttlSec) {
        String key = getKeyFor(id);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length > 250) {
            log.warn("The key exceeds 250 bytes ({} bytes), the entry was skipped: {}", keyBytes.length, key);
            return;
        }
        try {
            @SuppressWarnings("unchecked")
            Transcoder<Object> transcoder = memcachedClient.getTranscoder();
            if (value == null) {
                memcachedClient.set(key, ttlSec, nullValue, transcoder);

            } else {
                CachedData cachedData = transcoder.encode(value);
                int totalSize = keyBytes.length + cachedData.getData().length;
                if (totalSize > MAX_SIZE_BYTES) {
                    log.warn("For the key '{}' value is too large ({} bytes), skipping caching", key, totalSize);
                    return;
                }
                memcachedClient.set(key, ttlSec, cachedData, PASS_THROUGH_TRANSCODER);
            }
        } catch (Exception e) {
            log.error("Error on put id={}, key={}", id, key, e);
        }
    }

    public void delete(String id) {
        String key = getKeyFor(id);
        try {
            memcachedClient.delete(key);
        } catch (Exception e) {
            log.error("Error on delete id={}, key={}", id, key, e);
        }
    }

    private String getKeyFor(String id) {
        Objects.requireNonNull(id, "Param 'id' must not be null");
        return keyPrefix.formatted(id);
    }

    private static final Transcoder<CachedData> PASS_THROUGH_TRANSCODER = new Transcoder<>() {
        @Override
        public CachedData encode(CachedData data) {
            return data;
        }

        @Override
        public CachedData decode(CachedData data) {
            return data;
        }

        @Override public void setPrimitiveAsString(boolean primitiveAsString) {}
        @Override public void setPackZeros(boolean packZeros) {}
        @Override public void setCompressionThreshold(int to) {}
        @Override public boolean isPrimitiveAsString() { return false; }
        @Override public boolean isPackZeros() { return false; }
        @Override public void setCompressionMode(CompressionMode mode) {}
    };

}
