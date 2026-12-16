package ru.on8off.samples.databases.sqlite.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CounterServiceTest {
    @Autowired
    CounterService counterService;

    @Test
    void testCRUD() throws InterruptedException {
        var key = "test.key." + UUID.randomUUID();
        assertEquals(0, counterService.get(key));
        assertNull(counterService.getCounter(key));
        assertEquals(1, counterService.incrementAndGet(key,1));

        Thread.sleep(100);
        var counter = counterService.incrementAndGetCounter(key,10);
        assertEquals(11, counter.getValue());
        assertNotNull(counter.getCreatedAt());
        assertNotNull(counter.getUpdatedAt());
        assertTrue(counter.getCreatedAt().toEpochMilli() < counter.getUpdatedAt().toEpochMilli());

        Thread.sleep(100);
        counter = counterService.getCounter(key);
        assertEquals(11, counter.getValue());
        assertNotNull(counter.getCreatedAt());
        assertNotNull(counter.getUpdatedAt());
        assertTrue(counter.getCreatedAt().toEpochMilli() < counter.getUpdatedAt().toEpochMilli());

        assertEquals(11, counterService.get(key));

        counterService.delete(key);
    }
}