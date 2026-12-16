package ru.on8off.samples.databases.cassandra.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.cassandra.core.mapping.MapId;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.cassandra.repository.jpa.ElementRepository;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.Element;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.PagedRequest;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.PagedResult;

import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

import static org.springframework.data.cassandra.core.mapping.BasicMapId.id;

@Service
public class ElementService {
    @Autowired
    private ElementRepository elementRepository;

    public Element getById(UUID groupId, UUID id){
        MapId compositeId = id("elementGroupId", groupId).with("id", id);
        return elementRepository.findById(compositeId).orElse(null);
    }

    public Element create(Element newElement) {
        return elementRepository.save(newElement);
    }

    public Element update(Element updatedElement) {
        MapId compositeId = id("elementGroupId", updatedElement.getElementGroupId()).with("id", updatedElement.getId());
        Element currentElement = elementRepository.findById(compositeId)
                .orElseThrow(() -> new NoSuchElementException("Element not found: id=" + updatedElement.getId()));
        if(!Objects.equals(currentElement.getVersion(), updatedElement.getVersion())) {
            throw new OptimisticLockingFailureException("Version mismatch for Element id=%s, elementGroupId=%s: expected %d, actual %d"
                    .formatted(updatedElement.getId(),  updatedElement.getElementGroupId(), updatedElement.getVersion(), currentElement.getVersion()));
        }
        return elementRepository.save(updatedElement);
    }

    public void delete(UUID groupId, UUID id) {
        MapId compositeId = id("elementGroupId", groupId).with("id", id);
        elementRepository.deleteById(compositeId);
    }

    public PagedResult<Element> findAllByGroupId(UUID groupId, PagedRequest pagedRequest) {
        Slice<Element> slice = elementRepository.findAllByElementGroupId(groupId, pagedRequest.request());
        return PagedResult.of(slice);
    }

    public PagedResult<Element> findAllByGroupAndCreatedAt(UUID groupId, Instant createdAtFrom, Instant createdAtTo, PagedRequest pagedRequest) {
        Slice<Element> slice = elementRepository.findAllByGroupAndCreatedAtRange(groupId, createdAtFrom, createdAtTo, pagedRequest.request());
        return PagedResult.of(slice);
    }

    public PagedResult<Element> findAllByGroupAndUpdatedAt(UUID groupId, Instant updatedAttFrom, Instant updatedAtTo, PagedRequest pagedRequest) {
        Slice<Element> slice = elementRepository.findAllByGroupAndUpdatedAtRange(groupId, updatedAttFrom, updatedAtTo, pagedRequest.request());
        return PagedResult.of(slice);
    }

}
