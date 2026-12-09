package ru.on8off.samples.databases.zookeeper.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LocksRepositoryTest {
    @Autowired
    LocksRepository locksRepository;

    @Test
    void runWithLock() {
        var lockId = "test-lock-"+ UUID.randomUUID();
        var counter = new AtomicLong();
        Runnable work =  () -> {
            try {
                counter.incrementAndGet();
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        };

        List<Boolean> results;
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 2).mapToObj(i ->
                    CompletableFuture.supplyAsync(() -> locksRepository.runWithLock(lockId, 100, work), executor)
            ).toList();
            results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();
        }

        assertEquals(1, counter.get());
        assertTrue(results.contains(Boolean.TRUE));
        assertTrue(results.contains(Boolean.FALSE));
    }


    @Test
    void supplyWithLock() {
        var lockId = "test-lock-"+ UUID.randomUUID();
        var counter = new AtomicLong();
        Supplier<Long> supplier =  () -> {
            try {
                var i = counter.incrementAndGet();
                Thread.sleep(1000);
                return i ;
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        };

        List<Long> results;
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 2).mapToObj(i ->
                    CompletableFuture.supplyAsync(() -> locksRepository.supplyWithLock(lockId, 100, supplier), executor)
            ).toList();
            results = futures.stream()
                    .map(CompletableFuture::join)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();
        }

        assertEquals(1, counter.get());
        assertTrue(results.contains(1L));
    }

    @Test
    void testCleanUpLocks() {
        assertDoesNotThrow(() -> {
            locksRepository.cleanUpLocks();
        });
    }
}