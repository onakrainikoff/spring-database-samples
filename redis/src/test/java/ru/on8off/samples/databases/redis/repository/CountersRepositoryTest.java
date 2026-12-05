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
        assertEquals(0, repository.get(counterId));
        assertEquals(1, repository.increment(counterId, 1));
        assertEquals(3, repository.increment(counterId, 2));
        assertEquals(10, repository.increment(counterId, 7, 10));
        assertEquals(10, repository.get(counterId));

        assertNotNull(repository.getExpire(counterId));

        repository.delete(counterId);
        assertEquals(0, repository.get(counterId));

    }
}