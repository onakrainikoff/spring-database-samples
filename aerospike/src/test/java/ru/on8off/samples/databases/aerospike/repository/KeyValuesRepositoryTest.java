package ru.on8off.samples.databases.aerospike.repository;

import com.aerospike.client.IAerospikeClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.aerospike.TestcontainersConfiguration;
import tools.jackson.core.type.TypeReference;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class KeyValuesRepositoryTest {
    @Autowired
    IAerospikeClient aerospikeClient;
    @Value("${spring.data.aerospike.namespace}")
    String namespace;
    @Value("${spring.application.name}")
    String applicationPrefix;


    @Test
    void testDtoCRUD() {
        record DTO(Map<String, Integer> properties){};
        KeyValuesRepository<DTO> dtoKeyValueRepository = new KeyValuesRepository<> (namespace, applicationPrefix, "tests-dto", aerospikeClient, DTO.class);

        var id = "test-key-value-"+ UUID.randomUUID();
        var data = new DTO(Map.of("p1", 1));

        assertFalse(dtoKeyValueRepository.isExists(id));
        assertNull(dtoKeyValueRepository.get(id));

        dtoKeyValueRepository.put(id, data);
        var readData = dtoKeyValueRepository.get(id);
        assertNotNull(readData);
        assertEquals(data.properties(), readData.properties());

        Function<DTO,DTO> updateSupplier = (dto) -> {
            dto.properties().computeIfPresent("p1", (_,v) -> v + 1);
            return dto;
        };
        var updatedData = dtoKeyValueRepository.update(id, updateSupplier, 0, Duration.ofSeconds(1));
        assertNotNull(updatedData);
        assertEquals(2, updatedData.properties().get("p1"));
        readData = dtoKeyValueRepository.get(id);
        assertNotNull(readData);
        assertEquals(2, readData.properties().get("p1"));
        assertEquals(updatedData.properties(), readData.properties());

        dtoKeyValueRepository.put(id, null, 10);
        assertNull(dtoKeyValueRepository.get(id));
        assertTrue(dtoKeyValueRepository.isExists(id));
        assertNotNull(dtoKeyValueRepository.getExpire(id));

        dtoKeyValueRepository.delete(id);
        assertNull(dtoKeyValueRepository.get(id));
        assertFalse(dtoKeyValueRepository.isExists(id));
    }


    @Test
    void testJavaTypeCRUD() {
        KeyValuesRepository<Map<String, Integer>> mapKeyValueRepository = new KeyValuesRepository<>(namespace, applicationPrefix, "tests-java-type", aerospikeClient, new TypeReference<>() {});
        var id = "test-key-value-"+ UUID.randomUUID();
        var data = Map.of("p1", 1);

        assertFalse(mapKeyValueRepository.isExists(id));
        assertNull(mapKeyValueRepository.get(id));

        mapKeyValueRepository.put(id, data);
        var readData = mapKeyValueRepository.get(id);
        assertNotNull(readData);
        assertEquals(data, readData);

        Function<Map<String, Integer>,Map<String, Integer>> updateSupplier = (map) -> {
            map.computeIfPresent("p1", (_,v) -> v + 1);
            return map;
        };
        var updatedData = mapKeyValueRepository.update(id, updateSupplier, 0, Duration.ofSeconds(1));
        assertNotNull(updatedData);
        assertEquals(2, updatedData.get("p1"));
        readData = mapKeyValueRepository.get(id);
        assertNotNull(readData);
        assertEquals(2, readData.get("p1"));
        assertEquals(updatedData, readData);

        mapKeyValueRepository.put(id, null, 10);
        assertNull(mapKeyValueRepository.get(id));
        assertTrue(mapKeyValueRepository.isExists(id));
        assertNotNull(mapKeyValueRepository.getExpire(id));

        mapKeyValueRepository.delete(id);
        assertNull(mapKeyValueRepository.get(id));
        assertFalse(mapKeyValueRepository.isExists(id));
    }

}