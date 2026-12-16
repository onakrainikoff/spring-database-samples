package ru.on8off.samples.databases.anysql.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.anysql.repository.ElementRepository;
import ru.on8off.samples.databases.anysql.repository.entity.Element;
import ru.on8off.samples.databases.anysql.repository.entity.ElementGroup;
import ru.on8off.samples.databases.anysql.repository.projection.ElementGroupSummary;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ElementGroupServiceTest {
    @Autowired
    ElementGroupService elementGroupService;
    @Autowired
    ElementRepository elementRepository;

    @Test
    void testCRUD() throws InterruptedException {
        var groupName = "Test Group - " + UUID.randomUUID();
        var groupType = ElementGroup.ElementGroupType.TYPE1;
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
        updatingGroup.setCreatedAt(readGroup.getCreatedAt());
        updatingGroup.setUpdatedAt(readGroup.getUpdatedAt());
        updatingGroup.setVersion(readGroup.getVersion());
        updatingGroup.setName("Test Group - " + UUID.randomUUID());
        updatingGroup.setType(ElementGroup.ElementGroupType.TYPE2);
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
        assertThrowsExactly(ObjectOptimisticLockingFailureException.class, ()-> elementGroupService.update(updatingGroup));
        // delete
        elementGroupService.delete(id);
        assertNull(elementGroupService.getById(id));
    }

    @Test
    @Transactional
    @Rollback
    void testGetters(){
        var groupName = "Test Group - " + UUID.randomUUID();
        var groupType = ElementGroup.ElementGroupType.TYPE1;

        var newGroup = elementGroupService.create(new ElementGroup(groupName, groupType));
        assertNotNull(newGroup);
        assertNotNull(newGroup.getId());

        var readGroup = elementGroupService.getByName(groupName);
        assertNotNull(readGroup);
        assertEquals(newGroup.getId(), readGroup.getId());
        assertEquals(newGroup.getCreatedAt(), readGroup.getCreatedAt());
        assertEquals(newGroup.getUpdatedAt(), readGroup.getUpdatedAt());
        assertEquals(newGroup.getVersion(), readGroup.getVersion());
        assertEquals(newGroup.getName(), readGroup.getName());
        assertEquals(newGroup.getType(), readGroup.getType());

        var readGroups = elementGroupService.getByType(groupType);
        assertNotNull(readGroups);
        assertFalse(readGroups.isEmpty());
        assertTrue(readGroups.contains(newGroup));
    }

    @Test
    @Transactional
    @Rollback
    void testFind(){
        var groupName = "Test Group for find - " + UUID.randomUUID();
        var groupType = ElementGroup.ElementGroupType.TYPE1;

        var filter = "name=like='Test Group for find - '";
        var page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        elementGroupService.create(new ElementGroup(groupName, groupType));
        page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());

        filter = "name=like='Test Group for find - ';type=in=('TYPE2')";
        page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getTotalPages());

        filter = "name=like='Test Group for find - ';type=in=('TYPE1','TYPE2')";
        page = elementGroupService.find(filter, Pageable.ofSize(5));
        assertNotNull(page);
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getTotalPages());
    }

    @Test
    @Transactional
    @Rollback
    void testProjections(){
        var groupName = "Test Group for find - " + UUID.randomUUID();
        var groupType = ElementGroup.ElementGroupType.TYPE1;
        var group = elementGroupService.create(new ElementGroup(groupName, groupType));

        var groupsStatistic = elementGroupService.getGroupsStatistic();
        assertNotNull(groupsStatistic);
        assertFalse(groupsStatistic.isEmpty());
        var count = groupsStatistic.stream().filter(st-> st.id().equals(group.getId())).findFirst().map(ElementGroupSummary::elementCount).orElse(null);
        assertEquals(0, count);

        elementRepository.save(new Element("Test Group for find - " + UUID.randomUUID(), group));
        groupsStatistic = elementGroupService.getGroupsStatistic();
        assertNotNull(groupsStatistic);
        assertFalse(groupsStatistic.isEmpty());
        count = groupsStatistic.stream().filter(st-> st.id().equals(group.getId())).findFirst().map(ElementGroupSummary::elementCount).orElse(null);
        assertEquals(1, count);
    }
}