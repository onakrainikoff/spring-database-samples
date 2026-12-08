package ru.on8off.samples.databases.memcached.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Map;
import java.util.function.Function;

@Service
public class CachedService {

    public record DTO(Map<String, String> properties)implements Serializable {};

    @Cacheable(value = "test-cache", key = "#id")
    public DTO getDtoById(String id, Function<String, DTO> operation) {
        return operation.apply(id);
    }

    @Cacheable(value = "test-cache2", key = "#id")
    public Map<String, String> getJavaTypeById(String id, Function<String, Map<String, String>> operation) {
        return operation.apply(id);
    }
}
