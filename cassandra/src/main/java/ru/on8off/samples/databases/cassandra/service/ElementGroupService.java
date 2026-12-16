package ru.on8off.samples.databases.cassandra.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.cassandra.repository.jpa.ElementGroupRepository;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.ElementGroup;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.PagedRequest;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.PagedResult;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Service
public class ElementGroupService {
    @Autowired
    private ElementGroupRepository elementGroupRepository;

    public ElementGroup getById(UUID id){
        return elementGroupRepository.findById(id).orElse(null);
    }

    public ElementGroup create(ElementGroup newGroup) {
        return elementGroupRepository.save(newGroup);
    }

    public ElementGroup update(ElementGroup updatedGroup) {
        ElementGroup currentGroup = elementGroupRepository.findById(updatedGroup.getId())
                .orElseThrow(() -> new NoSuchElementException("ElementGroup not found: id=" + updatedGroup.getId()));
        if(!Objects.equals(currentGroup.getVersion(), updatedGroup.getVersion())) {
            throw new OptimisticLockingFailureException("Version mismatch for ElementGroup id=%s: expected %d, actual %d"
                    .formatted(updatedGroup.getId(), updatedGroup.getVersion(), currentGroup.getVersion()));
        }
        return elementGroupRepository.save(updatedGroup);
    }

    public void delete(UUID id){
        if (elementGroupRepository.existsById(id)) {
            elementGroupRepository.deleteById(id);
        }
    }

    public PagedResult<ElementGroup> findAll(PagedRequest pagedRequest) {
        Slice<ElementGroup> slice = elementGroupRepository.findAll(pagedRequest.request());
        return PagedResult.of(slice);
    }

    public PagedResult<UUID> findAllIds(PagedRequest pagedRequest) {
        Slice<ElementGroupRepository.IdOnly> slice = elementGroupRepository.findAllIds(pagedRequest.request());
        PagedResult<ElementGroupRepository.IdOnly> result = PagedResult.of(slice);
        return new PagedResult<>(
                result.items().stream().map(ElementGroupRepository.IdOnly::getId).toList(),
                result.nextPageState(),
                result.hasNext()
        );
    }


}
