package ru.on8off.samples.databases.memcached.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.function.Function;

@Service
public class CachedService {

    @Cacheable(value = "test-cache", key = "#id")
    public String getById(String id, Function<String, String> operation) {
        return operation.apply(id);
    }

    @Cacheable(value = "test-cache2", key = "#id")
    public Map<String, String> getById2(String id, Function<String, Map<String, String>> operation) {
        return operation.apply(id);
    }
}
