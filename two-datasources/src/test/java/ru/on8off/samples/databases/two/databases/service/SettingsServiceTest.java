package ru.on8off.samples.databases.two.databases.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import ru.on8off.samples.databases.two.databases.repository.mysql.entity.Settings;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SettingsServiceTest {
    @Autowired
    SettingsService settingsService;

    @Test
    void testCRUD() throws InterruptedException {
        var properties = Map.of("property1", "1");
        // create
        var newSettings = settingsService.create(new Settings(properties));
        assertNotNull(newSettings);
        assertNotNull(newSettings.getId());
        assertNotNull(newSettings.getCreatedAt());
        assertNotNull(newSettings.getUpdatedAt());
        assertEquals(0, newSettings.getVersion());
        assertNotNull(newSettings.getProperties());
        assertEquals(properties, newSettings.getProperties());
        // read
        var id = newSettings.getId();
        var readSettings = settingsService.getById(id);
        assertNotNull(readSettings);
        assertEquals(newSettings.getId(), readSettings.getId());
        assertEquals(newSettings.getCreatedAt().toEpochMilli(), readSettings.getCreatedAt().toEpochMilli());
        assertEquals(newSettings.getUpdatedAt().toEpochMilli(), readSettings.getUpdatedAt().toEpochMilli());
        assertEquals(newSettings.getVersion(), readSettings.getVersion());
        assertNotNull(readSettings.getProperties());
        assertEquals(newSettings.getProperties(), readSettings.getProperties());
        // update
        var updatingSettings = new Settings(Map.of("property1", "1", "property2", "2"));
        updatingSettings.setId(readSettings.getId());
        updatingSettings.setCreatedAt(readSettings.getCreatedAt());
        updatingSettings.setUpdatedAt(readSettings.getUpdatedAt());
        updatingSettings.setVersion(readSettings.getVersion());
        Thread.sleep(100);
        var updatedSettings = settingsService.update(updatingSettings);
        assertNotNull(updatedSettings);
        assertEquals(readSettings.getId(), updatedSettings.getId());
        assertEquals(readSettings.getCreatedAt().toEpochMilli(), updatedSettings.getCreatedAt().toEpochMilli());
        assertTrue(readSettings.getUpdatedAt().toEpochMilli() < updatedSettings.getUpdatedAt().toEpochMilli());
        assertTrue(readSettings.getVersion() < updatedSettings.getVersion());
        assertNotEquals(readSettings.getProperties(), updatedSettings.getProperties());
        assertEquals(updatingSettings.getProperties(), updatedSettings.getProperties());
        // update conflict
        assertThrowsExactly(ObjectOptimisticLockingFailureException.class, ()-> settingsService.update(readSettings));
        // delete
        settingsService.delete(id);
        assertNull(settingsService.getById(id));
    }
}