package ru.on8off.samples.databases.aerospike.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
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
        // create
        var newSettings = settingsService.save(new Settings(settingsId, properties));
        assertNotNull(newSettings);
        assertNotNull(newSettings.getId());
        assertNotNull(newSettings.getCreatedAt());
        assertNotNull(newSettings.getUpdatedAt());
        assertEquals(1, newSettings.getVersion());
        assertEquals(properties, newSettings.getProperties());
        // read
        var readSettings = settingsService.get(settingsId);
        assertNotNull(readSettings);
        assertEquals(newSettings.getId(), readSettings.getId());
        assertEquals(newSettings.getCreatedAt().toEpochMilli(), readSettings.getCreatedAt().toEpochMilli());
        assertEquals(newSettings.getUpdatedAt().toEpochMilli(),  readSettings.getUpdatedAt().toEpochMilli());
        assertEquals(newSettings.getProperties(), readSettings.getProperties());
        // update
        var updatingSettings = new Settings(settingsId, Map.of("p1", "2"));
        updatingSettings.setCreatedAt(readSettings.getCreatedAt());
        updatingSettings.setUpdatedAt(readSettings.getUpdatedAt());
        updatingSettings.setVersion(readSettings.getVersion());
        Thread.sleep(100);
        var updatedSettings = settingsService.save(updatingSettings);
        assertNotNull(updatedSettings);
        assertEquals(readSettings.getId(), updatedSettings.getId());
        assertEquals(readSettings.getCreatedAt().toEpochMilli(), updatedSettings.getCreatedAt().toEpochMilli());
        assertTrue(readSettings.getUpdatedAt().toEpochMilli() < updatedSettings.getUpdatedAt().toEpochMilli());
        assertNotEquals(readSettings.getProperties(), updatedSettings.getProperties());
        // updating conflict
        assertThrowsExactly(OptimisticLockingFailureException.class, ()->  settingsService.save(readSettings));
        // ttl
        updatedSettings.setTtl(10L);
        settingsService.save(updatedSettings);
        Thread.sleep(1500);
        updatedSettings = settingsService.get(settingsId);
        assertTrue(updatedSettings.getTtl() > 0 && updatedSettings.getTtl() < 10);
        // delete
        settingsService.delete(settingsId);
        assertNull(settingsService.get(settingsId));
    }


}