package ru.on8off.samples.databases.two.databases.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import ru.on8off.samples.databases.two.databases.repository.postgres.entity.Element;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ElementServiceTest {
    @Autowired
    ElementService elementService;


    @Test
    void testCRUD() throws InterruptedException {
        var elementName = "Test Element - " + UUID.randomUUID();
        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("testField1", 1);
        json.put("testField2", "Test");

        var newElement = elementService.create(new Element(elementName, json));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());
        assertNotNull(newElement.getCreatedAt());
        assertNotNull(newElement.getUpdatedAt());
        assertEquals(0, newElement.getVersion());
        assertEquals(elementName, newElement.getName());
        assertNotNull(newElement.getMetadata());

        var id = newElement.getId();
        var readElement = elementService.getById(id);
        assertNotNull(readElement);
        assertEquals(newElement.getId(), readElement.getId());
        assertEquals(newElement.getCreatedAt().toEpochMilli(), readElement.getCreatedAt().toEpochMilli());
        assertEquals(newElement.getUpdatedAt().toEpochMilli(), readElement.getUpdatedAt().toEpochMilli());
        assertEquals(newElement.getVersion(), readElement.getVersion());
        assertEquals(newElement.getName(), readElement.getName());
        assertNotNull(readElement.getMetadata());

        readElement.setName("Test Element - " + UUID.randomUUID());
        Thread.sleep(100);
        var updatedElement = elementService.update(readElement);
        assertNotNull(updatedElement);
        assertEquals(readElement.getId(), updatedElement.getId());
        assertEquals(readElement.getCreatedAt().toEpochMilli(), updatedElement.getCreatedAt().toEpochMilli());
        assertTrue(readElement.getUpdatedAt().isBefore(updatedElement.getUpdatedAt()));
        assertTrue(readElement.getVersion() < updatedElement.getVersion());
        assertEquals(readElement.getName(), updatedElement.getName());
        assertNotNull(updatedElement.getMetadata());

        assertThrowsExactly(ObjectOptimisticLockingFailureException.class, ()-> elementService.update(readElement));

        elementService.delete(id);
        assertNull(elementService.getById(id));
    }
}