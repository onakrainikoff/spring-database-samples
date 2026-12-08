package ru.on8off.samples.databases.redis.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;
import tools.jackson.core.type.TypeReference;

import javax.swing.*;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class KeyValuesRepositoryTest {
    @Autowired
    StringRedisTemplate redisTemplate;
    @Value("${spring.application.name}") String applicationPrefix;

    @Test
    void testCRUD() throws InterruptedException {
        KeyValuesRepository<Map<String, String>> mapKeyValueRepository = new KeyValuesRepository<>(applicationPrefix, "tests-java-type", redisTemplate, new TypeReference<>() {});
        var dataId = "test-key-value-"+ UUID.randomUUID();
        var data = Map.of("p1", "1");
        assertNull(mapKeyValueRepository.get(dataId));

        mapKeyValueRepository.put(dataId, data);
        var readData = mapKeyValueRepository.get(dataId);
        assertNotNull(readData);
        assertEquals(data, readData);

        record TestDto(Map<String, String> values){};
        KeyValuesRepository<TestDto> dtoKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-dto", redisTemplate, TestDto.class);

        var dataId2 = "test-key-value-"+ UUID.randomUUID();
        var data2 = new TestDto(Map.of("p1", "1"));
        assertNull(dtoKeyValueRepository.get(dataId2));

        dtoKeyValueRepository.put(dataId2, data2);
        var readData2 = dtoKeyValueRepository.get(dataId2);
        assertNotNull(readData2);
        assertEquals(data2.values(), readData2.values());


        KeyValuesRepository<TestDto> nullKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-null", redisTemplate, TestDto.class);
        var dataId3 = "test-key-value-"+ UUID.randomUUID();
        dtoKeyValueRepository.put(dataId3, null);
        assertNull(dtoKeyValueRepository.get(dataId3));
        assertTrue(dtoKeyValueRepository.isExists(dataId3));
    }
}