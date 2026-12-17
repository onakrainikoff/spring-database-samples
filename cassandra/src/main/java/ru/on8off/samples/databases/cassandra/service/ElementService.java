package ru.on8off.samples.databases.cassandra.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.cassandra.core.mapping.MapId;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.cassandra.repository.ElementRepository;
import ru.on8off.samples.databases.cassandra.repository.entity.Element;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedRequest;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedResult;

import java.time.Instant;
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

    public Element create(Element creating) {
        MapId compositeId = id("elementGroupId", creating.getElementGroupId()).with("id", creating.getId());
        if (elementRepository.existsById(compositeId)) {
            throw new IllegalArgumentException("Entity with id=%s already exists".formatted(compositeId));
        }
        return elementRepository.save(creating);
    }

    public Element update(Element updating) {
        MapId compositeId = id("elementGroupId", updating.getElementGroupId()).with("id", updating.getId());
        if (updating.getVersion() == null) {
            throw new IllegalArgumentException("Entity 'version' must not be null for update");
        }
        if (!elementRepository.existsById(compositeId)) {
            throw new IllegalArgumentException("Entity with id=%s not exists".formatted(updating.getId()));
        }
        return elementRepository.save(updating);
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
