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
    void testDtoCRUD() {
        record DTO(Map<String, Integer> properties) implements Serializable {};
        KeyValuesRepository<DTO> dtoKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-dto", memcachedClient);

        var id = "test-key-value-"+ UUID.randomUUID();
        var data = new DTO(Map.of("p1", 1));

        assertNull(dtoKeyValueRepository.getWrappedValue(id));
        assertNull(dtoKeyValueRepository.get(id));

        dtoKeyValueRepository.put(id, data, 1);
        var readData = dtoKeyValueRepository.get(id);
        assertNotNull(readData);
        assertEquals(data.properties(), readData.properties());

        dtoKeyValueRepository.put(id, new DTO(Map.of("p1", 2)), 0);
        var updatedData = dtoKeyValueRepository.get(id);
        assertNotNull(updatedData);
        assertEquals(2, updatedData.properties().get("p1"));

        dtoKeyValueRepository.put(id, null, 10);
        assertNull(dtoKeyValueRepository.get(id));
        assertNotNull(dtoKeyValueRepository.getWrappedValue(id));
        assertNull(dtoKeyValueRepository.getWrappedValue(id).get());

        dtoKeyValueRepository.delete(id);
        assertNull(dtoKeyValueRepository.get(id));
        assertNull(dtoKeyValueRepository.getWrappedValue(id));
    }

    @Test
    void testJavaTypeCRUD() {
        KeyValuesRepository<Map<String, Integer>> mapKeyValueRepository = new KeyValuesRepository<> (applicationPrefix, "tests-java-type", memcachedClient);
        var id = "test-key-value-"+ UUID.randomUUID();
        var data = Map.of("p1", 1);

        assertNull(mapKeyValueRepository.getWrappedValue(id));
        assertNull(mapKeyValueRepository.get(id));

        mapKeyValueRepository.put(id, data, 1);
        var readData = mapKeyValueRepository.get(id);
        assertNotNull(readData);
        assertEquals(data, readData);

        mapKeyValueRepository.put(id, Map.of("p1", 2), 0);
        var updatedData = mapKeyValueRepository.get(id);
        assertNotNull(updatedData);
        assertEquals(2, updatedData.get("p1"));

        mapKeyValueRepository.put(id, null, 10);
        assertNull(mapKeyValueRepository.get(id));
        assertNotNull(mapKeyValueRepository.getWrappedValue(id));
        assertNull(mapKeyValueRepository.getWrappedValue(id).get());

        mapKeyValueRepository.delete(id);
        assertNull(mapKeyValueRepository.get(id));
        assertNull(mapKeyValueRepository.getWrappedValue(id));
    }
}