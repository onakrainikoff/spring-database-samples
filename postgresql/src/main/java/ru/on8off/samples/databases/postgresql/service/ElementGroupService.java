package ru.on8off.samples.databases.postgresql.service;

import io.github.perplexhub.rsql.RSQLJPASupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.postgresql.repository.ElementGroupRepository;
import ru.on8off.samples.databases.postgresql.repository.entity.ElementGroup;
import ru.on8off.samples.databases.postgresql.repository.projection.ElementGroupSummary;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ElementGroupService {
    @Autowired
    private ElementGroupRepository elementGroupRepository;


    public Page<ElementGroup> find(String filter, Pageable pageable) {
        return find(RSQLJPASupport.toSpecification(filter), pageable);
    }

    public Page<ElementGroup> find(Specification<ElementGroup> filter, Pageable pageable) {
        return elementGroupRepository.findAll(filter, pageable);
    }

    public ElementGroup getById(Long id){
        return elementGroupRepository.findById(id).orElse(null);
    }


    public ElementGroup getByName(String name){
        return elementGroupRepository.findElementGroupByName(name);
    }


    public List<ElementGroup> getByType(ElementGroup.Type type){
        return elementGroupRepository.findElementGroupsByType(type);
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
    public void delete(Long id){
        elementGroupRepository.deleteById(id);
    }

    public List<ElementGroupSummary> getGroupsStatistic(){
        return elementGroupRepository.getGroupStatistic();
    }
}
