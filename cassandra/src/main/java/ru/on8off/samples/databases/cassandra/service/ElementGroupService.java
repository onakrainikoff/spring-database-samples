package ru.on8off.samples.databases.cassandra.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.cassandra.repository.ElementGroupRepository;
import ru.on8off.samples.databases.cassandra.repository.entity.ElementGroup;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedRequest;
import ru.on8off.samples.databases.cassandra.repository.paged.PagedResult;

import java.util.UUID;

@Service
public class ElementGroupService {
    @Autowired
    private ElementGroupRepository elementGroupRepository;

    public ElementGroup getById(UUID id){
        return elementGroupRepository.findById(id).orElse(null);
    }

    public ElementGroup create(ElementGroup creating) {
        if (elementGroupRepository.existsById(creating.getId())) {
            throw new IllegalArgumentException("Entity with id=%s already exists".formatted(creating.getId()));
        }
        return elementGroupRepository.save(creating);
    }

    public ElementGroup update(ElementGroup updating) {
        if (updating.getVersion() == null) {
            throw new IllegalArgumentException("Entity 'version' must not be null for update");
        }
        if (!elementGroupRepository.existsById(updating.getId())) {
            throw new IllegalArgumentException("Entity with id=%s not exists".formatted(updating.getId()));
        }
        return elementGroupRepository.save(updating);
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
