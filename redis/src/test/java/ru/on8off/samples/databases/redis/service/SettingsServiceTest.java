package ru.on8off.samples.databases.redis.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;
import ru.on8off.samples.databases.redis.repository.entity.Settings;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SettingsServiceTest {
    @Autowired
    SettingsService settingsService;
    @Autowired
    StringRedisTemplate redisTemplate;

    @Test
    void testCRUD() throws InterruptedException {
        var settingsId = "test-settings-"+ UUID.randomUUID();
        Map<String, String> properties = Map.of("p1", "1");
        // create
        var newSettings =  settingsService.save(new Settings(settingsId, properties));
        assertNotNull(newSettings);
        assertNotNull(newSettings.getId());
        assertNotNull(newSettings.getCreatedAt());
        assertNotNull(newSettings.getUpdatedAt());
        assertEquals(properties, newSettings.getProperties());
        // read
        var readSettings = settingsService.get(settingsId);
        assertNotNull(readSettings);
        assertEquals(settingsId, readSettings.getId());
        assertEquals(newSettings.getCreatedAt().toEpochMilli(), readSettings.getCreatedAt().toEpochMilli());
        assertEquals(readSettings.getUpdatedAt().toEpochMilli(), newSettings.getCreatedAt().toEpochMilli());
        assertEquals(properties, readSettings.getProperties());
        // update
        var updatingSettings = new Settings(readSettings.getId(), readSettings.getProperties());
        updatingSettings.setCreatedAt(readSettings.getCreatedAt());
        updatingSettings.setUpdatedAt(readSettings.getUpdatedAt());
        updatingSettings.setProperties(Map.of("p1", "2"));
        var updatedSettings = settingsService.save(updatingSettings);
        assertNotNull(updatedSettings);
        assertEquals(readSettings.getId(), updatedSettings.getId());
        assertEquals(readSettings.getCreatedAt().toEpochMilli(), updatedSettings.getCreatedAt().toEpochMilli());
        assertTrue(readSettings.getUpdatedAt().toEpochMilli() < updatedSettings.getUpdatedAt().toEpochMilli());
        assertNotEquals(readSettings.getProperties(), updatedSettings.getProperties());
        assertEquals(updatingSettings.getProperties(), updatedSettings.getProperties());
        // ttl
        var ttl = redisTemplate.getExpire(settingsId);
        assertTrue(ttl == null || ttl < 1);
        updatedSettings.setTtl(10L);
        settingsService.save(updatedSettings);
        assertNotNull(redisTemplate.getExpire(settingsId));
        // delete
        settingsService.delete(settingsId);
        assertNull(settingsService.get(settingsId));
    }


}