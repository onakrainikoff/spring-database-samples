package ru.on8off.samples.databases.cassandra.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import ru.on8off.samples.databases.cassandra.repository.entity.*;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedRequest;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ElementGroupServiceTest {
    @Autowired
    ElementGroupService elementGroupService;

    @Test
    void testCRUD() throws InterruptedException {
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
        updatingGroup.setUpdatedAt(readGroup.getUpdatedAt());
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
    void testFindAll() {
        List<UUID> groupIds = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            var group = new ElementGroup("Test Group - " + i + " - "+ UUID.randomUUID(), ElementGroup.Type.TYPE1);
            groupIds.add(elementGroupService.create(group).getId());
        }

        List<UUID> results = new ArrayList<>();
        int countPages = 0;
        var request = new PagedRequest(5);
        do {
            PagedResult<ElementGroup> pagedResult = elementGroupService.findAll(request);
            request = pagedResult.next(request.pageSize());
            results.addAll(pagedResult.items().stream().map(ElementGroup::getId).toList());
            countPages ++;
        } while (request != null);

        assertTrue(countPages >= 3);
        for (UUID groupId : groupIds) {
            assertTrue(results.contains(groupId));
        }
    }

    @Test
    void testFindAllIds() {
        List<UUID> groupIds = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            var group = new ElementGroup("Test Group - " + i + " - "+ UUID.randomUUID(), ElementGroup.Type.TYPE1);
            groupIds.add(elementGroupService.create(group).getId());
        }

        List<UUID> results = new ArrayList<>();
        int countPages = 0;
        var request = new PagedRequest(5);
        do {
            PagedResult<UUID> pagedResult = elementGroupService.findAllIds(request);
            request = pagedResult.next(request.pageSize());
            results.addAll(pagedResult.items());
            countPages ++;
        } while (request != null);

        assertTrue(countPages >= 3);
        for (UUID groupId : groupIds) {
            assertTrue(results.contains(groupId));
        }

    }
}