package ru.on8off.samples.databases.mongodb.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Pageable;
import ru.on8off.samples.databases.mongodb.repository.entity.Element;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementGroup;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ElementGroupServiceTest {
    @Autowired
    ElementGroupService elementGroupService;
    @Autowired
    ElementService elementService;

    @Test
    void testCRUD() {
        var groupName = "Test Group - " + UUID.randomUUID();
        var groupType = ElementGroup.Type.TYPE1;
        // create
        var newGroup = elementGroupService.create(new ElementGroup(groupName, groupType));
        assertNotNull(newGroup);
        assertNotNull(newGroup.getId());
        assertNotNull(newGroup.getCreatedAt());
        assertNotNull(newGroup.getUpdatedAt());
        assertEquals(0, newGroup.getVersion());
        assertEquals(groupName, newGroup.getName());
        assertEquals(groupType, newGroup.getType());
        // read
        var id = newGroup.getId();
        var readGroup = elementGroupService.getById(id);
        assertNotNull(readGroup);
        assertEquals(newGroup.getId(), readGroup.getId());
        assertEquals(newGroup.getCreatedAt().toEpochMilli(), readGroup.getCreatedAt().toEpochMilli());
        assertEquals(newGroup.getUpdatedAt().toEpochMilli(), readGroup.getUpdatedAt().toEpochMilli());
        assertEquals(newGroup.getVersion(), readGroup.getVersion());
        assertEquals(newGroup.getName(), readGroup.getName());
        assertEquals(newGroup.getType(), readGroup.getType());
        // update
        var updatingGroup = new ElementGroup();
        updatingGroup.setId(readGroup.getId());
        updatingGroup.setVersion(readGroup.getVersion());
        updatingGroup.setName("Test Group - " + UUID.randomUUID());
        updatingGroup.setType(ElementGroup.Type.TYPE2);
        var updatedGroup = elementGroupService.update(updatingGroup);
        assertNotNull(updatedGroup);
        assertEquals(readGroup.getId(), updatedGroup.getId());
        assertEquals(readGroup.getCreatedAt().toEpochMilli(), updatedGroup.getCreatedAt().toEpochMilli());
        assertTrue(readGroup.getUpdatedAt().toEpochMilli() < updatedGroup.getUpdatedAt().toEpochMilli());
        assertTrue(readGroup.getVersion() < updatedGroup.getVersion());
        assertNotEquals(readGroup.getName(), updatedGroup.getName());
        assertNotEquals(readGroup.getType(), updatedGroup.getType());
        assertEquals(updatingGroup.getName(), updatedGroup.getName());
        assertEquals(updatingGroup.getType(), updatedGroup.getType());
        // updating conflict
        assertThrowsExactly(OptimisticLockingFailureException.class, ()-> elementGroupService.update(readGroup));
        // delete
        elementGroupService.delete(id);
        assertNull(elementGroupService.getById(id));
    }

    @Test
    void testGetters(){
        var groupName = "Test Group - " + UUID.randomUUID();
        var groupType = ElementGroup.Type.TYPE1;

        var newGroup = elementGroupService.create(new ElementGroup(groupName, groupType));
        assertNotNull(newGroup);
        assertNotNull(newGroup.getId());

        var readGroup = elementGroupService.getByName(groupName);
        assertNotNull(readGroup);
        assertEquals(newGroup.getId(), readGroup.getId());
        assertEquals(newGroup.getCreatedAt().toEpochMilli(), readGroup.getCreatedAt().toEpochMilli());
        assertEquals(newGroup.getUpdatedAt().toEpochMilli(), readGroup.getUpdatedAt().toEpochMilli());
        assertEquals(newGroup.getVersion(), readGroup.getVersion());
        assertEquals(newGroup.getName(), readGroup.getName());
        assertEquals(newGroup.getType(), readGroup.getType());

        var readGroups = elementGroupService.getByType(groupType);
        assertNotNull(readGroups);
        assertFalse(readGroups.isEmpty());
        assertTrue(readGroups.contains(newGroup));
    }

    @Test

    void testFind(){
        var uuid = UUID.randomUUID();
        var groupName = "Test Group for find - %s".formatted(uuid) ;
        var groupType = ElementGroup.Type.TYPE1;

        var filter = "name~'* - %s'".formatted(uuid);
        var page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        elementGroupService.create(new ElementGroup(groupName, groupType));
        page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

        filter = "name~'* - %s' and type in ['TYPE2']".formatted(uuid);
        page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        filter = "name~'* - %s' and type in ['TYPE1','TYPE2']".formatted(uuid);
        page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());
    }

    @Test
    void testProjections(){
        var group1 = elementGroupService.create(new ElementGroup("Test Group for find - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));
        var group2 = elementGroupService.create(new ElementGroup("Test Group for find - " + UUID.randomUUID(), ElementGroup.Type.TYPE1));

        var groupsStatistic = elementGroupService.getGroupsStatistic();
        assertNotNull(groupsStatistic);
        assertFalse(groupsStatistic.isEmpty());
        var statGroup1 = groupsStatistic.stream().filter(s -> s.id().equals(group1.getId())).findFirst().orElse(null);
        var statGroup2 = groupsStatistic.stream().filter(s -> s.id().equals(group2.getId())).findFirst().orElse(null);
        assertEquals(0, statGroup1.elementCount());
        assertEquals(0, statGroup2.elementCount());

        elementService.create(new Element("Test Element for find - " + UUID.randomUUID(), group1));
        elementService.create(new Element("Test Element for find - " + UUID.randomUUID(), group1));
        groupsStatistic = elementGroupService.getGroupsStatistic();
        assertNotNull(groupsStatistic);
        assertFalse(groupsStatistic.isEmpty());
        statGroup1 = groupsStatistic.stream().filter(s -> s.id().equals(group1.getId())).findFirst().orElse(null);
        statGroup2 = groupsStatistic.stream().filter(s -> s.id().equals(group2.getId())).findFirst().orElse(null);
        assertEquals(2, statGroup1.elementCount());
        assertEquals(0, statGroup2.elementCount());
    }
}