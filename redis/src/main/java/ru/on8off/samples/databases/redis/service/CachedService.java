package ru.on8off.samples.databases.redis.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class CachedService {

    @Cacheable(value = "test-cache", key = "#id")
    public String getById(String id, Function<String, String> operation) {
        return operation.apply(id);
    }
}
