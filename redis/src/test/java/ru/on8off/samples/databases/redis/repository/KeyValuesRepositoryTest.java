package ru.on8off.samples.databases.redis.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;
import ru.on8off.samples.databases.redis.repository.entity.Settings;

import javax.swing.*;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class KeyValuesRepositoryTest {
    @Autowired
    KeyValuesRepository keyValuesRepository;

    @Test
    void testCRUD() throws InterruptedException {
        var dataId = "test-key-value-"+ UUID.randomUUID();
        var data = Map.of("p1", "1");
        var mapType = new ParameterizedTypeReference<Map<String, String>>() {};
        assertNull(keyValuesRepository.get(dataId, mapType));

        keyValuesRepository.put(dataId, data);
        var readData = keyValuesRepository.get(dataId, mapType);
        assertNotNull(readData);
        assertEquals(data, readData);

        var dataId2 = "test-key-value-"+ UUID.randomUUID();
        var data2 = new Settings(dataId2, Map.of("p1", "1"));
        assertNull(keyValuesRepository.get(dataId2, Settings.class));

        keyValuesRepository.put(dataId2, data2);
        var readData2 = keyValuesRepository.get(dataId2, Settings.class);
        assertNotNull(readData2);
        assertEquals(data2.getProperties(), readData2.getProperties());
    }
}