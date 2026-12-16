package ru.on8off.samples.databases.postgresql.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.postgresql.repository.jdbc.entity.Settings;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SettingsServiceTest {

    @Autowired
    SettingsService settingsService;

    @Test
    void testCRUD() {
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
        // update when not exists
        assertThrowsExactly(IllegalArgumentException.class, ()-> settingsService.update(new Settings(properties)));
        // atomic update
        var updatedSettings2 = settingsService.getAndUpdate(id, settings -> {
            Integer i = Integer.valueOf(settings.getProperties().get("p1"));
            settings.getProperties().put("p1", String.valueOf(i+1));
            return settings;
        });
        assertNotNull(updatedSettings2);
        assertEquals(updatedSettings.getId(), updatedSettings2.getId());
        assertEquals(updatedSettings.getCreatedAt().toEpochMilli(), updatedSettings2.getCreatedAt().toEpochMilli());
        assertTrue(updatedSettings.getUpdatedAt().toEpochMilli() < updatedSettings2.getUpdatedAt().toEpochMilli());
        assertNotEquals(updatedSettings.getProperties(), updatedSettings2.getProperties());
        assertEquals("3", updatedSettings2.getProperties().get("p1"));
        // delete
        settingsService.delete(id);
        assertNull(settingsService.getById(id));
    }
}