package ru.on8off.samples.databases.mongodb.service;


import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Pageable;
import ru.on8off.samples.databases.mongodb.repository.ElementGroupRepository;
import ru.on8off.samples.databases.mongodb.repository.entity.Element;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementGroup;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementItem;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Map;
import java.util.Set;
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
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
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
        elementService.delete(id);
        assertNull(elementService.getById(id));
    }

    @Test
    public void testJson(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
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

        newElement = elementService.update(element);
        assertNotNull(newElement);
        assertNotNull(newElement.getMetadata());
        assertEquals(1, newElement.getMetadata().get("testField1").asInt());
        assertEquals("Test", newElement.getMetadata().get("testField2").asString());
    }

    @Test
    public void testList(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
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
    public void testMap(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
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
    void testGetter(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
        var items = Set.of(new ElementItem("test1", "Test number 1"), new ElementItem("test2", "Test number 2"));
        var newElement = elementService.create(new Element(elementName, elementGroup, items));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());
        assertNotNull(newElement.getItems());
        assertEquals(2, newElement.getItems().size());

        var readElements = elementService.getByName(elementName);
        assertNotNull(readElements);
        assertFalse(readElements.isEmpty());
        assertTrue(readElements.contains(newElement));
        assertNotNull(newElement.getItems());
        assertEquals(2, newElement.getItems().size());

        readElements = elementService.getByGroupId(elementGroup.getId());
        assertNotNull(readElements);
        assertFalse(readElements.isEmpty());
        assertTrue(readElements.contains(newElement));
        assertNotNull(newElement.getItems());
        assertEquals(2, newElement.getItems().size());

        var readItems = elementService.getItems(newElement.getId());
        assertNotNull(readItems);
        assertFalse(readItems.isEmpty());
        assertEquals(2, readItems.size());
        assertEquals(items, readItems);
    }

    @Test
    void testItemsCrud(){
        var elementName = "Test Element - " + UUID.randomUUID();
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
        var newElement = elementService.create(new Element(elementName, elementGroup));
        assertNotNull(newElement);
        assertNotNull(newElement.getId());
        assertNotNull(newElement.getVersion());
        assertNotNull(newElement.getItems());
        assertTrue(newElement.getItems().isEmpty());

        var item1 = new ElementItem("test1", "Test number 1");
        var item2 = new ElementItem("test2", "Test number 2");
        var item3 = new ElementItem("test1", "Test number 3");
        elementService.addItem(newElement.getId(), item1);
        elementService.addItem(newElement.getId(), item2);
        elementService.addItem(newElement.getId(), item3);
        var readElement = elementService.getById(newElement.getId());
        assertNotNull(readElement);
        assertEquals(newElement.getId(), readElement.getId());
        assertEquals(newElement.getCreatedAt().toEpochMilli(), readElement.getCreatedAt().toEpochMilli());
        assertTrue(newElement.getUpdatedAt().toEpochMilli() < readElement.getUpdatedAt().toEpochMilli());
        assertTrue(newElement.getVersion() < readElement.getVersion());
        assertTrue(readElement.getItems().contains(item1));
        assertTrue(readElement.getItems().contains(item2));
        assertEquals(2, readElement.getItems().size());

        elementService.deleteItem(newElement.getId(), item1.getCode());
        var readElement2 = elementService.getById(newElement.getId());
        assertNotNull(readElement2);
        assertEquals(readElement.getId(), readElement2.getId());
        assertEquals(readElement.getCreatedAt().toEpochMilli(), readElement2.getCreatedAt().toEpochMilli());
        assertTrue(readElement.getUpdatedAt().toEpochMilli() < readElement2.getUpdatedAt().toEpochMilli());
        assertTrue(readElement.getVersion() < readElement2.getVersion());
        assertFalse(readElement2.getItems().contains(item1));
        assertTrue(readElement2.getItems().contains(item2));
        assertEquals(1, readElement2.getItems().size());

        elementService.updateItem(newElement.getId(), item2.getCode(), "Test");
        var readElement3 = elementService.getById(newElement.getId());
        assertNotNull(readElement3);
        assertEquals(readElement2.getId(), readElement3.getId());
        assertEquals(readElement2.getCreatedAt().toEpochMilli(), readElement3.getCreatedAt().toEpochMilli());
        assertTrue(readElement2.getUpdatedAt().toEpochMilli() < readElement3.getUpdatedAt().toEpochMilli());
        assertTrue(readElement2.getVersion() < readElement3.getVersion());
        assertEquals(1, readElement3.getItems().size());
        assertEquals(item2.getCode(), readElement3.getItems().stream().toList().get(0).getCode());
        assertEquals("Test", readElement3.getItems().stream().toList().get(0).getName());
    }


    @Test
    void testFind(){
        var uuid = UUID.randomUUID();
        var elementName = "Test Element for find - %s".formatted(uuid);
        var elementGroup = elementGroupRepository.save(new ElementGroup("Test Group - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));

        var filter = "name~'* - %s'".formatted(uuid);
        var page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        var element = new Element(elementName, elementGroup);
        element.setTags(List.of("tag1"));
        element = elementService.create(element);

        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

        filter = "name~'* - %s' and elementGroup.$id in ['%s']".formatted(uuid, new ObjectId().toHexString());
        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        filter = "name~'* - %s' and elementGroup.$id in ['%s', '%s']".formatted(uuid, new ObjectId().toHexString(), elementGroup.getId());
         page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

        filter = "name~'* - %s' and 'tag2' in tags".formatted(uuid);
        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        filter = "name~'* - %s' and ('tag2' in tags or 'tag1' in tags)".formatted(uuid);
        page = elementService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

    }
}