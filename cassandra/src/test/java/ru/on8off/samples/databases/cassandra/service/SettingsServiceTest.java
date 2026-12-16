package ru.on8off.samples.databases.cassandra.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.cassandra.repository.cql.entity.Settings;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SettingsServiceTest {
    @Autowired
    SettingsService settingsService;

    @Test
    void testCRUD() throws InterruptedException {
        var properties = Map.of("p1", "1");
        // create
        var newSettings = settingsService.create(new Settings(properties));
        assertNotNull(newSettings);
        assertNotNull(newSettings.getId());
        assertNotNull(newSettings.getCreatedAt());
        assertNotNull(newSettings.getUpdatedAt());
        assertEquals(properties, newSettings.getProperties());
        // read
        var id = newSettings.getId();
        var readSettings = settingsService.getById(id);
        assertNotNull(readSettings);
        assertEquals(newSettings.getId(), readSettings.getId());
        assertEquals(newSettings.getCreatedAt().toEpochMilli(), readSettings.getCreatedAt().toEpochMilli());
        assertEquals(newSettings.getUpdatedAt().toEpochMilli(), readSettings.getUpdatedAt().toEpochMilli());
        assertEquals(newSettings.getProperties(), readSettings.getProperties());
        // update
        var updatingSettings = new Settings(readSettings.getProperties());
        updatingSettings.setId(readSettings.getId());
        updatingSettings.setUpdatedAt(readSettings.getUpdatedAt());
        updatingSettings.setProperties(Map.of("p1", "2"));
        var updatedSettings = settingsService.update(updatingSettings);
        assertNotNull(updatedSettings);
        assertEquals(readSettings.getId(), updatedSettings.getId());
        assertEquals(readSettings.getCreatedAt().toEpochMilli(), updatedSettings.getCreatedAt().toEpochMilli());
        assertTrue(readSettings.getUpdatedAt().toEpochMilli() < updatedSettings.getUpdatedAt().toEpochMilli());
        assertNotEquals(readSettings.getProperties(), updatedSettings.getProperties());
        assertEquals(updatingSettings.getProperties(), updatedSettings.getProperties());
        // create when already exists
        assertThrowsExactly(IllegalArgumentException.class, ()-> settingsService.create(readSettings));
        // update when not exists
        assertThrowsExactly(IllegalArgumentException.class, ()-> settingsService.update(new Settings(properties)));
        // delete
        settingsService.delete(id);
        assertNull(settingsService.getById(id));
    }
}