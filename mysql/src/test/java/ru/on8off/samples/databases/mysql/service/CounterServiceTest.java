package ru.on8off.samples.databases.mysql.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.mysql.repository.jdbc.entity.Counter;

import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CounterServiceTest {

    @Autowired
    CounterService counterService;

    @Test
    void create() {
        var counterName = "Test Counter - " + UUID.randomUUID();
        var newCounter = counterService.create(new Counter(counterName));
        assertNotNull(newCounter);
        assertNotNull(newCounter.getId());
        assertNotNull(newCounter.getCreatedAt());
        assertNotNull(newCounter.getUpdatedAt());
        assertEquals(counterName, newCounter.getName());
        assertEquals(0L, newCounter.getValue());

        var id = newCounter.getId();
        var readCounter = counterService.getById(id);
        assertNotNull(readCounter);
        assertEquals(newCounter.getId(), readCounter.getId());
        assertEquals(newCounter.getCreatedAt(), readCounter.getCreatedAt());
        assertEquals(newCounter.getUpdatedAt(), readCounter.getUpdatedAt());
        assertEquals(newCounter.getName(), readCounter.getName());
        assertEquals(newCounter.getValue(), readCounter.getValue());

        readCounter.setName("Test Counter - " + UUID.randomUUID());
        readCounter.setValue(10L);
        var updatedCounter = counterService.update(readCounter);
        assertNotNull(updatedCounter);
        assertEquals(readCounter.getId(), updatedCounter.getId());
        assertEquals(readCounter.getCreatedAt(), updatedCounter.getCreatedAt());
        assertTrue(readCounter.getUpdatedAt().isBefore(updatedCounter.getUpdatedAt()));
        assertEquals(readCounter.getName(), updatedCounter.getName());
        assertEquals(readCounter.getValue(), updatedCounter.getValue());

        assertTrue(counterService.delete(id));
        assertNull(counterService.getById(id));

    }

    @Test
    void testIncrement() {
        var counterName = "Test Counter - " + UUID.randomUUID();
        var newCounter = counterService.create(new Counter(counterName));
        assertNotNull(newCounter);
        assertNotNull(newCounter.getId());
        assertNotNull(newCounter.getCreatedAt());
        assertNotNull(newCounter.getUpdatedAt());
        assertEquals(counterName, newCounter.getName());
        assertEquals(0L, newCounter.getValue());

        var id = newCounter.getId();
        try(var executor =Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) {
                executor.submit(()-> counterService.increment(id, 1));
            }
        }


        var readCounter = counterService.getById(id);
        assertNotNull(readCounter);
        assertEquals(100, readCounter.getValue());
    }

    @Test
    void testGetForUpdate() {
        var counterName = "Test Counter - " + UUID.randomUUID();
        var newCounter = counterService.create(new Counter(counterName));
        assertNotNull(newCounter);
        assertNotNull(newCounter.getId());
        assertNotNull(newCounter.getCreatedAt());
        assertNotNull(newCounter.getUpdatedAt());
        assertEquals(counterName, newCounter.getName());
        assertEquals(0L, newCounter.getValue());

        var id = newCounter.getId();
        try(var executor =Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) {
                executor.submit(()-> {
                    counterService.getAndUpdate(id, (counter) -> new Counter(counter.getId(), counter.getName(), counter.getValue() + 1));
                });
            }
        }

        var readCounter = counterService.getById(id);
        assertNotNull(readCounter);
        assertEquals(100, readCounter.getValue());
    }
}