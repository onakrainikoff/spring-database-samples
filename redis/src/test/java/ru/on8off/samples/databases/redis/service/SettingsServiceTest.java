package ru.on8off.samples.databases.redis.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;
import ru.on8off.samples.databases.redis.repository.entity.Settings;

import java.util.HashMap;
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

        var properties = new HashMap<String, String>();
        properties.put("p1", "1");

        assertNull(settingsService.get(settingsId));

        var newSettings =  new Settings(settingsId, properties);
        Thread.sleep(100);
        settingsService.save(newSettings);

        var readSettings = settingsService.get(settingsId);
        assertNotNull(readSettings);
        assertEquals(settingsId, readSettings.getId());
        assertEquals(newSettings.getCreatedAt(), readSettings.getCreatedAt());
        assertTrue(readSettings.getUpdatedAt().isAfter(newSettings.getCreatedAt()));
        assertEquals(properties, readSettings.getProperties());

        var updatedSettings = settingsService.get(settingsId);
        updatedSettings.setProperties(Map.of("p1", "2"));
        settingsService.save(updatedSettings);
        updatedSettings = settingsService.get(settingsId);
        assertNotNull(updatedSettings);
        assertEquals(readSettings.getId(), updatedSettings.getId());
        assertEquals(readSettings.getCreatedAt(), updatedSettings.getCreatedAt());
        assertTrue(updatedSettings.getUpdatedAt().isAfter(readSettings.getCreatedAt()));
        assertNotEquals(readSettings.getProperties(), updatedSettings.getProperties());

        var ttl = redisTemplate.getExpire(settingsId);
        assertTrue(ttl == null || ttl < 1);
        updatedSettings.setTtl(10L);
        settingsService.save(updatedSettings);
        assertNotNull(redisTemplate.getExpire(settingsId));

        settingsService.delete(settingsId);
        assertNull(settingsService.get(settingsId));
    }


}