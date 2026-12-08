package ru.on8off.samples.databases.aerospike.cache;


import com.aerospike.client.IAerospikeClient;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.Cache;
import ru.on8off.samples.databases.aerospike.repository.KeyValuesRepository;

import java.util.concurrent.Callable;

public class AerospikeSpringCache implements Cache {
    private final KeyValuesRepository<Object> keyValuesRepository;
    private final String name;
    private final IAerospikeClient aerospikeClient;
    private final int ttlSec;

    public AerospikeSpringCache(String namespace, String applicationSetPrefix, String name, IAerospikeClient aerospikeClient, int ttlSec) {
        this.name = name;
        this.aerospikeClient = aerospikeClient;
        this.ttlSec = ttlSec;
        this.keyValuesRepository = new KeyValuesRepository<>(namespace,applicationSetPrefix +"__cache__", name, aerospikeClient, Object.class);
    }


    @Override
    public String getName() {
        return name;
    }

    @Override
    public Object getNativeCache() {
        return aerospikeClient;
    }

    @Override
    public @Nullable ValueWrapper get(Object key) {
        try {
            if(key.toString().isBlank()) {
                return null;
            }
            return keyValuesRepository.getWrappedValue(key.toString());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public @Nullable <T> T get(Object key, @Nullable Class<T> type) {
        if(key.toString().isBlank()) {
            return null;
        }
        ValueWrapper wrapper = get(key);
        return (wrapper != null) ? (T) wrapper.get() : null;
    }

    @Override
    public @Nullable <T> T get(Object key, Callable<T> valueLoader) {
        ValueWrapper wrapper = get(key);
        if (wrapper != null) {
            return (T) wrapper.get();
        }
        try {
            T value = valueLoader.call();
            put(key, value);
            return value;
        } catch (Exception e) {
            throw new ValueRetrievalException(key, valueLoader, e);
        }
    }

    @Override
    public void put(Object key, @Nullable Object value) {
        if(key.toString().isBlank()) {
            return;
        }
        try {
            keyValuesRepository.put(key.toString(), value, ttlSec);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void evict(Object key) {
        if(key.toString().isBlank()) {
            return;
        }
        keyValuesRepository.delete(key.toString());
    }

    @Override
    public void clear() {
        keyValuesRepository.deleteAll();
    }
}
