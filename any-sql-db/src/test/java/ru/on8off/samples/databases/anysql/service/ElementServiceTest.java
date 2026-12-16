package ru.on8off.samples.databases.anysql.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.anysql.repository.ElementGroupRepository;
import ru.on8off.samples.databases.anysql.repository.entity.Element;
import ru.on8off.samples.databases.anysql.repository.entity.ElementGroup;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ElementServiceTest {
    @Autowired
    ElementService elementService;
    @Autowired
    ElementGroupRepository elementGroupRepository;

    @Test
    void testCRUD() throws InterruptedException {
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.ElementGroupType.TYPE1));
        // create
        var newElement = elementService.create(new Element(elementName, elementGroup));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());
        assertNotNull(newElement.getCreatedAt());
        assertNotNull(newElement.getUpdatedAt());
        assertEquals(0, newElement.getVersion());
        assertEquals(elementName, newElement.getName());
        assertEquals(elementGroup, newElement.getElementGroup());
        // read
        var id = newElement.getId();
        var readElement = elementService.getById(id);
        assertNotNull(readElement);
        assertEquals(newElement.getId(), readElement.getId());
        assertEquals(newElement.getCreatedAt().toEpochMilli(), readElement.getCreatedAt().toEpochMilli());
        assertEquals(newElement.getUpdatedAt().toEpochMilli(), readElement.getUpdatedAt().toEpochMilli());
        assertEquals(newElement.getVersion(), readElement.getVersion());
        assertEquals(newElement.getName(), readElement.getName());
        assertEquals(newElement.getElementGroup(), readElement.getElementGroup());
        // update
        var updatingElement = new Element(readElement.getName(), readElement.getElementGroup());
        updatingElement.setId(readElement.getId());
        updatingElement.setCreatedAt(readElement.getCreatedAt());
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
        assertThrowsExactly(ObjectOptimisticLockingFailureException.class, ()-> elementService.update(readElement));
        // delete
        elementService.delete(id);
        assertNull(elementService.getById(id));
    }

    @Test
    @Transactional
    @Rollback
    public void testJson(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.ElementGroupType.TYPE1));
        var element = new Element();
        element.setName(elementName);
        element.setElementGroup(elementGroup);
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getMetadata());

        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("testField1", 1);
        json.put("testField2", "Test");
        element.setMetadata(json);

        newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getMetadata());
        assertEquals(1, newElement.getMetadata().get("testField1").asInt());
        assertEquals("Test", newElement.getMetadata().get("testField2").asString());
    }

    @Test
    @Transactional
    @Rollback
    public void testJsonArray(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.ElementGroupType.TYPE1));
        var element = new Element();
        element.setName(elementName);
        element.setElementGroup(elementGroup);
        element.setTags(List.of("test0", "test1"));
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getTags());
        assertEquals(2, newElement.getTags().size());
        assertTrue(newElement.getTags().contains("test1"));
    }

    @Test
    @Transactional
    @Rollback
    public void testJsonMap(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.ElementGroupType.TYPE1));
        var element = new Element();
        element.setName(elementName);
        element.setElementGroup(elementGroup);
        element.setProperties(Map.of("testKey", "testValue"));
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getProperties());
        assertEquals(1, newElement.getProperties().size());
        assertEquals("testValue", newElement.getProperties().get("testKey"));
    }

    @Test
    @Transactional
    @Rollback
    void testGetter(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.ElementGroupType.TYPE1));

        var newElement = elementService.create(new Element(elementName, elementGroup));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());

        var readElements = elementService.getByName(elementName);
        assertNotNull(readElements);
        assertFalse(readElements.isEmpty());
        assertTrue(readElements.contains(newElement));
    }

    @Test
    @Transactional
    @Rollback
    void testFind(){
        var elementName = "Test Element for find - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.ElementGroupType.TYPE1));

        var filter = "name=like='Test Element for find - '";
        var page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        var element = new Element(elementName, elementGroup);
        element.setTags(List.of("test0", "test1"));
        element.setProperties(Map.of("testKey", "testValue"));
        elementService.create(element);
        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

        filter = "name=like='Test Element for find - ';elementGroup.type=in=('TYPE2')";
        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        filter = "name=like='Test Element for find - ';elementGroup.type=in=('TYPE1','TYPE2')";
        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

    }
}