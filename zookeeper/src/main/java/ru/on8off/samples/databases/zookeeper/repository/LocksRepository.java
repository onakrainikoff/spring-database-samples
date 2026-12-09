package ru.on8off.samples.databases.zookeeper.repository;

import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.springframework.integration.zookeeper.lock.ZookeeperLockRegistry;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.function.Supplier;

@Repository
@Slf4j
public class LocksRepository {
    private final ZookeeperLockRegistry lockRegistry;

    public LocksRepository(CuratorFramework client) {
        ZookeeperLockRegistry.KeyToPathStrategy unboundedStrategy = new ZookeeperLockRegistry.KeyToPathStrategy() {
            @Override
            public String pathFor(String key) {
                if (key == null || key.isBlank() || key.equals(".") || key.equals("..")) {
                    throw new IllegalArgumentException("Invalid lock key: " + key);
                }
                String sanitizedKey = key.replaceAll("[^a-zA-Z0-9._-]", "_");
                return "/locks/" + sanitizedKey;
            }

            @Override
            public boolean bounded() {
                return false;
            }
        };

        this.lockRegistry = new ZookeeperLockRegistry(client, unboundedStrategy);
    }

    public Lock getLock(String id) {
        return lockRegistry.obtain(id);
    }

    public <T> Optional<T> supplyWithLock(String id, long waitMs, Supplier<T> supplier) {
        Lock lock = getLock(id);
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

    public boolean runWithLock(String id, long waitMs, Runnable runnable) {
        return supplyWithLock(id, waitMs, () -> {
            runnable.run();
            return Boolean.TRUE;
        }).isPresent();
    }

    private void safeUnlock(Lock lock, String id) {
        try {
            lock.unlock();
        } catch (Exception e) {
            log.warn("Failed to release ZooKeeper lock for id={}. It will be released automatically on session expiration.", id, e);
        }
    }

    @Scheduled(fixedRate = 60000)
    public void cleanUpLocks() {
        lockRegistry.expireUnusedOlderThan(300_000);
    }

}
