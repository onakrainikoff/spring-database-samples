package ru.on8off.samples.databases.redis.repository;

import lombok.Getter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Keys pattern: {applicationPrefix}:locks:{lockId}
 * Examples:
 *  example-application:locks:user-creation-id123456789
 *
 */
@Component
@Getter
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

    public RLock getLock(String lockId) {
        String key = getKeyFor(lockId);
        return redissonClient.getLock(key);
    }

    public boolean doWithLock(String lockId, long waiteMs, Runnable runnable) {
        RLock lock = getLock(lockId);
        try {
            boolean isLocked = lock.tryLock(waiteMs, TimeUnit.MILLISECONDS);
            if (!isLocked) {
                return false;
            }
            try {
                runnable.run();
                return true;
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("The thread is interrupted while waiting for a lock for lockId=" + lockId, e);
        }
    }

    private String getKeyFor(String lockId) {
        Objects.requireNonNull(lockId, "Param 'lockId' must not be null");
        return keyPrefix.formatted(lockId);
    }
}
