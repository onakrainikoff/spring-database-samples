package ru.on8off.samples.databases.redis.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CountersRepositoryTest {
    @Autowired
    CountersRepository repository;


    @Test
    void testCRUD() {
        var counterId = "test-counter-"+ UUID.randomUUID();

        assertFalse(repository.isExists(counterId));
        assertEquals(0, repository.get(counterId));

        assertEquals(1, repository.increment(counterId, null));
        assertEquals(0, repository.decrement(counterId, null));

        assertEquals(10, repository.addAndGet(counterId, 10L, null));
        assertEquals(-10, repository.addAndGet(counterId, -20L, null));

        assertEquals(-10, repository.get(counterId));
        repository.reset(counterId, null);
        assertEquals(0, repository.get(counterId));

        assertNull(repository.getExpire(counterId));
        repository.reset(counterId, 10);
        assertNotNull(repository.getExpire(counterId));

        repository.delete(counterId);
        assertEquals(0, repository.get(counterId));
        assertFalse(repository.isExists(counterId));
    }
}