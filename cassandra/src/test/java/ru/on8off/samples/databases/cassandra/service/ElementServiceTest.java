package ru.on8off.samples.databases.cassandra.service;

import com.datastax.oss.driver.api.core.uuid.Uuids;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import ru.on8off.samples.databases.cassandra.repository.entity.*;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedRequest;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedResult;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ElementServiceTest {
    @Autowired
    ElementService elementService;

    @Test
    void testCRUD() throws InterruptedException {
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroupId = Uuids.timeBased();
        // create
        var newElement = elementService.create(new Element(elementName, elementGroupId));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());
        assertNotNull(newElement.getCreatedAt());
        assertNotNull(newElement.getUpdatedAt());
        assertEquals(0, newElement.getVersion());
        assertEquals(elementName, newElement.getName());
        assertEquals(elementGroupId, newElement.getElementGroupId());
        // read
        var id = newElement.getId();
        var readElement = elementService.getById(elementGroupId, id);
        assertNotNull(readElement);
        assertEquals(newElement.getId(), readElement.getId());
        assertEquals(newElement.getCreatedAt().toEpochMilli(), readElement.getCreatedAt().toEpochMilli());
        assertEquals(newElement.getUpdatedAt().toEpochMilli(), readElement.getUpdatedAt().toEpochMilli());
        assertEquals(newElement.getVersion(), readElement.getVersion());
        assertEquals(newElement.getName(), readElement.getName());
        assertEquals(newElement.getElementGroupId(), readElement.getElementGroupId());
        // update
        var updatingElement = new Element(readElement.getName(), readElement.getElementGroupId());
        updatingElement.setId(readElement.getId());
        updatingElement.setUpdatedAt(readElement.getUpdatedAt());
        updatingElement.setVersion(readElement.getVersion());
        updatingElement.setName("Test Element - " + UUID.randomUUID());
        Thread.sleep(100);
        var updatedElement = elementService.update(updatingElement);
        assertNotNull(updatedElement);
        assertEquals(readElement.getId(), updatedElement.getId());
        assertEquals(readElement.getCreatedAt().toEpochMilli(), updatedElement.getCreatedAt().toEpochMilli());
        assertTrue(readElement.getUpdatedAt().toEpochMilli() < updatedElement.getUpdatedAt().toEpochMilli());
        assertTrue(readElement.getVersion() < updatedElement.getVersion());
        assertNotEquals(readElement.getName(), updatedElement.getName());
        assertEquals(updatingElement.getName(), updatedElement.getName());
        // updating conflict
        assertThrowsExactly(OptimisticLockingFailureException.class, ()-> elementService.update(readElement));
        // delete
        elementService.delete(elementGroupId, id);
        assertNull(elementService.getById(elementGroupId, id));
    }

    @Test
    public void testJson(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroupId = Uuids.timeBased();
        var element = new Element(elementName, elementGroupId);
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getMetadata());
        var id = element.getId();
        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("testField1", 1);
        json.put("testField2", "Test");
        element.setMetadata(json);

        newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getMetadata());
        assertEquals(1, newElement.getMetadata().get("testField1").asInt());
        assertEquals("Test", newElement.getMetadata().get("testField2").asString());
        elementService.delete(elementGroupId, id);
        assertNull(elementService.getById(elementGroupId, id));
    }

    @Test
    public void testList(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroupId = Uuids.timeBased();
        var element = new Element(elementName, elementGroupId);
        element.setTags(List.of("test0", "test1"));
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getTags());
        assertEquals(2, newElement.getTags().size());
        assertTrue(newElement.getTags().contains("test1"));
        var id = element.getId();
        elementService.delete(elementGroupId, id);
        assertNull(elementService.getById(elementGroupId, id));
    }

    @Test
    public void testMap(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroupId = Uuids.timeBased();
        var element = new Element(elementName, elementGroupId);
        element.setProperties(Map.of("testKey", "testValue"));
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getProperties());
        assertEquals(1, newElement.getProperties().size());
        assertEquals("testValue", newElement.getProperties().get("testKey"));
        var id = element.getId();
        elementService.delete(elementGroupId, id);
        assertNull(elementService.getById(elementGroupId, id));
    }

    @Test
    void testFindAllByGroupId() {
        var elementGroupId = Uuids.timeBased();
        List<UUID> elementIds = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            var element = new Element("Test Element - " + i + " - "+ UUID.randomUUID(), elementGroupId);
            elementIds.add(elementService.create(element).getId());
        }

        List<UUID> results = new ArrayList<>();
        int countPages = 0;
        var request = new PagedRequest(5);
        do {
            PagedResult<Element> pagedResult = elementService.findAllByGroupId(elementGroupId, request);
            request = pagedResult.next(request.pageSize());
            results.addAll(pagedResult.items().stream().map(Element::getId).toList());
            countPages ++;
        } while (request != null);

        assertTrue(countPages >= 3);
        for (UUID elementId : elementIds) {
            assertTrue(results.contains(elementId));
        }
    }

    @Test
    void testFindAllByGroupIdAndCreatedAt() throws InterruptedException {
        var elementGroupId = Uuids.timeBased();
        List<UUID> elementIds = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            var element = new Element("Test Element - " + i + " - "+ UUID.randomUUID(), elementGroupId);
            elementIds.add(elementService.create(element).getId());
        }
        Thread.sleep(1500);
        List<UUID> elementIds2 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            var element = new Element("Test Element - " + i + " - "+ UUID.randomUUID(), elementGroupId);
            elementIds2.add(elementService.create(element).getId());
        }
        List<UUID> results = new ArrayList<>();
        int countPages = 0;
        var request = new PagedRequest(5);
        do {
            PagedResult<Element> pagedResult = elementService.findAllByGroupAndCreatedAt(elementGroupId, Instant.now().minus(1, ChronoUnit.SECONDS), Instant.now(), request);
            request = pagedResult.next(request.pageSize());
            results.addAll(pagedResult.items().stream().map(Element::getId).toList());
            countPages ++;
        } while (request != null);

        assertTrue(countPages >= 2);
        for (UUID elementId : elementIds) {
            assertFalse(results.contains(elementId));
        }
        for (UUID elementId : elementIds2) {
            assertTrue(results.contains(elementId));
        }
    }

    @Test
    void testFindAllByGroupIdAndUpdatedAt() throws InterruptedException {
        var elementGroupId = Uuids.timeBased();
        List<UUID> elementIds = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            var element = new Element("Test Element - " + i + " - "+ UUID.randomUUID(), elementGroupId);
            elementIds.add(elementService.create(element).getId());
        }
        Thread.sleep(1500);
        List<UUID> elementIds2 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            var element = new Element("Test Element - " + i + " - "+ UUID.randomUUID(), elementGroupId);
            elementIds2.add(elementService.create(element).getId());
        }
        List<UUID> results = new ArrayList<>();
        int countPages = 0;
        var request = new PagedRequest(5);
        do {
            PagedResult<Element> pagedResult = elementService.findAllByGroupAndUpdatedAt(elementGroupId, Instant.now().minus(1, ChronoUnit.SECONDS), Instant.now(), request);
            request = pagedResult.next(request.pageSize());
            results.addAll(pagedResult.items().stream().map(Element::getId).toList());
            countPages ++;
        } while (request != null);

        assertTrue(countPages >= 2);
        for (UUID elementId : elementIds) {
            assertFalse(results.contains(elementId));
        }
        for (UUID elementId : elementIds2) {
            assertTrue(results.contains(elementId));
        }
    }

}