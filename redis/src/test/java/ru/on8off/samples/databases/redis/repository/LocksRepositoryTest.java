package ru.on8off.samples.databases.redis.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LocksRepositoryTest {

    @Autowired
    LocksRepository locksRepository;

    @Test
    void doWithLock() {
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
                    CompletableFuture.supplyAsync(() -> locksRepository.doWithLock(lockId, 100, work), executor)
            ).toList();
            results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();
        }

        assertEquals(1, counter.get());
        assertTrue(results.contains(Boolean.TRUE));
        assertTrue(results.contains(Boolean.FALSE));

    }
}