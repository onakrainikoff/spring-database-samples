package ru.on8off.samples.databases.postgresql.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.postgresql.repository.jpa.ElementGroupRepository;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.Element;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroup;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroupType;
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
    void testCRUD() {
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroupType.TYPE1));

        var newElement = elementService.create(new Element(elementName, elementGroup));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());
        assertNotNull(newElement.getCreatedAt());
        assertNotNull(newElement.getUpdatedAt());
        assertEquals(0, newElement.getVersion());
        assertEquals(elementName, newElement.getName());
        assertEquals(elementGroup, newElement.getElementGroup());

        var id = newElement.getId();
        var readElement = elementService.getById(id);
        assertNotNull(readElement);
        assertEquals(newElement.getId(), readElement.getId());
        assertEquals(newElement.getCreatedAt(), readElement.getCreatedAt());
        assertEquals(newElement.getUpdatedAt(), readElement.getUpdatedAt());
        assertEquals(newElement.getVersion(), readElement.getVersion());
        assertEquals(newElement.getName(), readElement.getName());
        assertEquals(newElement.getElementGroup(), readElement.getElementGroup());

        readElement.setName("Test Element - " + UUID.randomUUID());
        var updatedElement = elementService.update(readElement);
        assertNotNull(updatedElement);
        assertEquals(readElement.getId(), updatedElement.getId());
        assertEquals(readElement.getCreatedAt(), updatedElement.getCreatedAt());
        assertTrue(readElement.getUpdatedAt().isBefore(updatedElement.getUpdatedAt()));
        assertTrue(readElement.getVersion() < updatedElement.getVersion());
        assertEquals(readElement.getName(), updatedElement.getName());
        assertEquals(readElement.getElementGroup(), updatedElement.getElementGroup());

        assertThrowsExactly(ObjectOptimisticLockingFailureException.class, ()-> elementService.update(readElement));

        elementService.delete(id);
        assertNull(elementService.getById(id));
    }

    @Test
    @Transactional
    @Rollback
    public void testJsonB(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroupType.TYPE1));
        var element = new Element();
        element.setName(elementName);
        element.setElementGroup(elementGroup);
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getJson());

        ObjectNode json = new ObjectMapper().createObjectNode();
        json.put("testField1", 1);
        json.put("testField2", "Test");
        element.setJson(json);

        newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getJson());
        assertEquals(1, newElement.getJson().get("testField1").asInt());
        assertEquals("Test", newElement.getJson().get("testField2").asString());
    }

    @Test
    @Transactional
    @Rollback
    public void testHStore(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroupType.TYPE1));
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
    public void testArray(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroupType.TYPE1));
        var element = new Element();
        element.setName(elementName);
        element.setElementGroup(elementGroup);
        element.setTags(new String[]{"test0", "test1"});
        var newElement = elementService.create(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getTags());
        assertEquals(2, newElement.getTags().length);
        assertTrue(List.of(newElement.getTags()).contains("test1"));
    }


    @Test
    @Transactional
    @Rollback
    void testGetter(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroupType.TYPE1));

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
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroupType.TYPE1));

        var filter = "name=like='Test Element for find - '";
        var page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        var element = new Element(elementName, elementGroup);
        element.setTags(new String[]{"tag1"});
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