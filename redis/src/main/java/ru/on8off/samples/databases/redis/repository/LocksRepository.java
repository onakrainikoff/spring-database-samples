package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.function.Supplier;

/**
 * Keys pattern: {applicationPrefix}:locks:{id}
 * Examples:
 *  example-application:locks:user-creation-id123456789
 *
 */
@Repository
@Getter
@Slf4j
public class LocksRepository {
    private final String applicationPrefix;
    private static final String repositoryPrefix = "locks";
    private final String keyPrefix;
    private RedissonClient redissonClient;

    public LocksRepository(
            @Value("${spring.application.name}") String applicationPrefix,
            RedissonClient redissonClient
    ) {
        this.applicationPrefix = applicationPrefix;
        this.keyPrefix = "%s:%s:".formatted(applicationPrefix, repositoryPrefix) + "%s";
        this.redissonClient = redissonClient;
    }

    public RLock getLock(String id) {
        String key = getKeyFor(id);
        return redissonClient.getLock(key);
    }

    public <T> Optional<T> executeWithLock(String id, long waitMs, Supplier<T> supplier) {
        RLock lock = getLock(id);
        try {
            boolean isLocked = lock.tryLock(waitMs, TimeUnit.MILLISECONDS);
            if (!isLocked) {
                return Optional.empty();
            }
            try {
                return Optional.ofNullable(supplier.get());
            } finally {
                safeUnlock(lock, id);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Thread interrupted while waiting for lock id=" + id, e);
        }
    }

    public boolean executeWithLock(String id, long waitMs, Runnable runnable) {
        return executeWithLock(id, waitMs, () -> {
            runnable.run();
            return Boolean.TRUE;
        }).isPresent();
    }

    private void safeUnlock(RLock lock, String id) {
        try {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        } catch (Exception e) {
            log.warn("Failed to release Redis lock for id={}. It will be released automatically on session expiration.", id, e);
        }
    }

    private String getKeyFor(String id) {
        Objects.requireNonNull(id, "Param 'id' must not be null");
        return keyPrefix.formatted(id);
    }
}
