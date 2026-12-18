package ru.on8off.samples.databases.mongodb.service;


import com.turkraft.springfilter.converter.FilterQueryConverter;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.mongodb.repository.ElementGroupRepository;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementGroup;
import ru.on8off.samples.databases.mongodb.repository.projection.ElementGroupSummary;


import java.util.List;

@Service
public class ElementGroupService {
    @Autowired
    private ElementGroupRepository elementGroupRepository;
    @Autowired
    private FilterQueryConverter filterQueryConverter;

    public Page<ElementGroup> find(String filterString, Pageable pageable) {
        Document filterDoc = (filterString != null && !filterString.isBlank())
                ? filterQueryConverter.convertToDocument(filterString, ElementGroup.class)
                : new Document();
        return elementGroupRepository.findAllByFilter(filterDoc, pageable);
    }

    public ElementGroup getById(String id){
        return elementGroupRepository.findById(id).orElse(null);
    }


    public ElementGroup getByName(String name){
        return elementGroupRepository.findByName(name).orElse(null);
    }


    public List<ElementGroup> getByType(ElementGroup.Type type){
        return elementGroupRepository.findAllByType(type);
    }

    @Transactional
    public ElementGroup create(ElementGroup creating) {
        if (creating.getId() != null) {
            throw new IllegalArgumentException("Entity 'id' must be null for create, but actually id=%s".formatted(creating.getId()));
        }
        if (creating.getVersion() != null) {
            throw new IllegalArgumentException("Entity 'version' must be null for create, but actually version=%s".formatted(creating.getVersion()));
        }
        return elementGroupRepository.save(creating);
    }

    @Transactional
    public ElementGroup update(ElementGroup updating) {
        if (updating.getId() == null) {
            throw new IllegalArgumentException("Entity 'id' must not be null for update");
        }
        if (updating.getVersion() == null) {
            throw new IllegalArgumentException("Entity 'version' must not be null for update");
        }
        ElementGroup current = elementGroupRepository.findById(updating.getId())
                .orElseThrow(() -> new IllegalArgumentException("Entity with id=%s not exists".formatted(updating.getId())));
        updating.setCreatedAt(current.getCreatedAt());
        return elementGroupRepository.save(updating);
    }

    @Transactional
    public void delete(String id){
        elementGroupRepository.deleteById(id);
    }

    public List<ElementGroupSummary> getGroupsStatistic(){
        return elementGroupRepository.getGroupStatistic();
    }
}
