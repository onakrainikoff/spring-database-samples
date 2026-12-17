package ru.on8off.samples.databases.sqlite.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class KeyValueServiceTest {
    @Autowired
    KeyValueService keyValueService;
    ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testCRUD() {
        var data = Map.of("test1", 1, "test2", 2);
        var key = "test.key." + UUID.randomUUID();

        var newKeyValue = keyValueService.put(key, objectMapper.valueToTree(data), 60);
        assertNotNull(newKeyValue);
        assertNotNull(newKeyValue.getCreatedAt());
        assertNotNull(newKeyValue.getUpdatedAt());
        assertNotNull(newKeyValue.getExpiresAt());
        assertTrue(newKeyValue.getExpiresAt().toEpochMilli() > newKeyValue.getUpdatedAt().toEpochMilli());
        assertNotNull(newKeyValue.getValue());
        var newKeyValueData = objectMapper.treeToValue(newKeyValue.getValue(), new TypeReference<Map<String, Integer>>() {});
        assertEquals(data, newKeyValueData);

        var updatedData  = Map.of("test1", 1);
        var updatedKeyValue = keyValueService.put(key, objectMapper.valueToTree(updatedData), 60);
        assertNotNull(updatedKeyValue);
        assertEquals(newKeyValue.getCreatedAt().toEpochMilli(), updatedKeyValue.getCreatedAt().toEpochMilli());
        assertTrue(newKeyValue.getUpdatedAt().toEpochMilli() < updatedKeyValue.getUpdatedAt().toEpochMilli());
        assertTrue(newKeyValue.getExpiresAt().toEpochMilli() < updatedKeyValue.getExpiresAt().toEpochMilli());
        assertNotNull(updatedKeyValue.getValue());
        var updatedKeyValueData = objectMapper.treeToValue(updatedKeyValue.getValue(), new TypeReference<Map<String, Integer>>() {});
        assertEquals(updatedData, updatedKeyValueData);
        assertNotEquals(newKeyValueData, updatedKeyValueData);

        var reedKeyValue = keyValueService.get(key);
        assertNotNull(reedKeyValue);
        assertEquals(updatedKeyValue.getCreatedAt().toEpochMilli(), reedKeyValue.getCreatedAt().toEpochMilli());
        assertEquals(updatedKeyValue.getUpdatedAt().toEpochMilli(), reedKeyValue.getUpdatedAt().toEpochMilli());
        assertEquals(updatedKeyValue.getExpiresAt().toEpochMilli(), reedKeyValue.getExpiresAt().toEpochMilli());
        assertEquals(updatedKeyValue.getValue(), reedKeyValue.getValue());;

        keyValueService.delete(key);
        assertNull(keyValueService.get(key));
    }

    @Test
    @Transactional
    @Rollback
    void testExpirationAndDeleteExpired() throws InterruptedException {
        var key = "test.key." + UUID.randomUUID();
        keyValueService.put(key, objectMapper.valueToTree(Map.of("test3", 3)), null);

        for (int i = 0; i < 10; i++) {
            keyValueService.put("test.key." + UUID.randomUUID(), objectMapper.valueToTree(Map.of("test3", 3)), 1);
        }
        Thread.sleep(1500);
        assertEquals(10, keyValueService.deleteExpired(50));
        assertNotNull(keyValueService.get(key));

        keyValueService.put(key, objectMapper.valueToTree(Map.of("test4", 4)), 1);
        Thread.sleep(1500);
        assertNull(keyValueService.get(key));
        assertEquals(1, keyValueService.deleteExpired(50));
    }

}