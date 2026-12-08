package ru.on8off.samples.databases.aerospike.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.aerospike.TestcontainersConfiguration;
import ru.on8off.samples.databases.aerospike.repository.entity.Settings;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SettingsServiceTest {
    @Autowired
    SettingsService settingsService;

    @Test
    void testCRUD() throws InterruptedException {
        var settingsId = "test-settings-"+ UUID.randomUUID();

        Map<String, String> properties = Map.of("p1", "1");
        assertNull(settingsService.get(settingsId));

        var newSettings =  new Settings(settingsId, properties);
        Thread.sleep(100);
        settingsService.save(newSettings);

        var readSettings = settingsService.get(settingsId);
        assertNotNull(readSettings);
        assertEquals(settingsId, readSettings.getId());
        assertEquals(newSettings.getCreatedAt().toEpochMilli(), readSettings.getCreatedAt().toEpochMilli());
        assertTrue(readSettings.getUpdatedAt().isAfter(newSettings.getCreatedAt()));
        assertEquals(properties, readSettings.getProperties());

        var updatedSettings = settingsService.get(settingsId);
        updatedSettings.setProperties(Map.of("p1", "2"));
        settingsService.save(updatedSettings);
        updatedSettings = settingsService.get(settingsId);
        assertNotNull(updatedSettings);
        assertEquals(readSettings.getId(), updatedSettings.getId());
        assertEquals(readSettings.getCreatedAt().toEpochMilli(), updatedSettings.getCreatedAt().toEpochMilli());
        assertTrue(updatedSettings.getUpdatedAt().isAfter(readSettings.getCreatedAt()));
        assertNotEquals(readSettings.getProperties(), updatedSettings.getProperties());

        updatedSettings.setTtl(10L);
        settingsService.save(updatedSettings);
        Thread.sleep(1500);
        updatedSettings = settingsService.get(settingsId);
        assertTrue(updatedSettings.getTtl() > 0 && updatedSettings.getTtl() < 10);

        settingsService.delete(settingsId);
        assertNull(settingsService.get(settingsId));
    }


}