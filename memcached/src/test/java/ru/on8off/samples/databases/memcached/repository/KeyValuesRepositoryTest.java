package ru.on8off.samples.databases.memcached.repository;

import net.rubyeye.xmemcached.MemcachedClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import ru.on8off.samples.databases.memcached.TestcontainersConfiguration;

import java.io.Serializable;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class KeyValuesRepositoryTest {

    @Value("${spring.application.name}")
    String applicationPrefix;
    @Autowired
    MemcachedClient memcachedClient;

    @Test
    void testCRUD() throws InterruptedException {
        KeyValuesRepository<Map<String, String>> mapKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-java-type", memcachedClient);
        var dataId = "test-key-value-"+ UUID.randomUUID();
        var data = Map.of("p1", "1");
        assertNull(mapKeyValueRepository.get(dataId));

        mapKeyValueRepository.put(dataId, data, 10);
        var readData = mapKeyValueRepository.get(dataId);
        assertNotNull(readData);
        assertEquals(data, readData);

        record TestDto(Map<String, String> values)  implements Serializable {}
        KeyValuesRepository<TestDto> dtoKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-dto", memcachedClient);
        var dataId2 = "test-key-value-"+ UUID.randomUUID();
        var data2 = new TestDto(Map.of("p1", "1"));
        assertNull(dtoKeyValueRepository.get(dataId2));

        dtoKeyValueRepository.put(dataId2, data2, 1);
        var readData2 = dtoKeyValueRepository.get(dataId2);
        assertNotNull(readData2);
        assertEquals(data2.values(), readData2.values());

        KeyValuesRepository<TestDto> nullKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-null", memcachedClient);
        var dataId3 = "test-key-value-"+ UUID.randomUUID();
        nullKeyValueRepository.put(dataId3, null, 1);
        assertNull(nullKeyValueRepository.get(dataId3));
        assertNotNull(nullKeyValueRepository.getWrappedValue(dataId3));
        assertNull(nullKeyValueRepository.getWrappedValue(dataId3).get());

    }
}