package ru.on8off.samples.databases.redis.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RateLimitersRepositoryTest {

    @Autowired
    RateLimitersRepository rateLimitersRepository;

    @Test
    void testGreedyRateLimiter() throws InterruptedException {
        var rateLimiterId = "test-rate-limiter-"+ UUID.randomUUID();
        var limiter = rateLimitersRepository.getGreedyRateLimiter(rateLimiterId, 10, 10);
        var results = runAsync(()-> rateLimitersRepository.doWithRateLimiter(limiter, () -> {}) ,100);
        long countSuccess = results.stream().filter(r -> r == 0).count();
        assertEquals(10,countSuccess);

        Thread.sleep(1500);

        results = runAsync(()-> rateLimitersRepository.doWithRateLimiter(limiter, () -> {}) ,100);
        countSuccess = results.stream().filter(r -> r == 0).count();
        assertEquals(10, countSuccess);
    }

    @Test
    void testThrottlingRateLimiter() throws InterruptedException {
        var rateLimiterId = "test-rate-limiter-"+ UUID.randomUUID();
        var limiter = rateLimitersRepository.getThrottlingRateLimiter(rateLimiterId, 100);
        var results = runAsync(()-> rateLimitersRepository.doWithRateLimiter(limiter, () -> {}) ,100);
        long countSuccess = results.stream().filter(r -> r == 0).count();
        assertEquals(1,countSuccess);

        Thread.sleep(1500);

        results = runAsync(()-> rateLimitersRepository.doWithRateLimiter(limiter, () -> {}) ,100);
        countSuccess = results.stream().filter(r -> r == 0).count();
        assertEquals(1, countSuccess);
    }

    private List<Long> runAsync(Supplier<Long> task, int times) {
        try (ExecutorService executorService =  Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Long>> completableFutures = new ArrayList<>();
            for (int i = 0; i < times; i++) {
                completableFutures.add(CompletableFuture.supplyAsync(task, executorService));
            }
            return completableFutures.stream().map(CompletableFuture::join).toList();
        }
    }
}