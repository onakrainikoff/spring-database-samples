package ru.on8off.samples.databases.postgresql.service;

import io.github.perplexhub.rsql.RSQLJPASupport;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.postgresql.repository.jpa.ElementGroupRepository;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroup;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroupType;
import ru.on8off.samples.databases.postgresql.repository.jpa.projections.ElementGroupSummary;

import java.util.List;
import java.util.Objects;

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

    public ElementGroup getById(Integer id){
        return elementGroupRepository.findById(id).orElse(null);
    }


    public ElementGroup getByName(String name){
        return elementGroupRepository.findElementGroupByName(name);
    }


    public List<ElementGroup> getByType(ElementGroupType type){
        return elementGroupRepository.findElementGroupsByType(type);
    }

    @Transactional
    public ElementGroup create(ElementGroup newGroup) {
        return elementGroupRepository.save(newGroup);
    }

    @Transactional
    public ElementGroup update(ElementGroup updatedGroup) {
        ElementGroup currentGroup = elementGroupRepository.findById(updatedGroup.getId())
                .orElseThrow(() -> new EntityNotFoundException("ElementGroup not found: id=" + updatedGroup.getId()));
        if(!Objects.equals(currentGroup.getVersion(), updatedGroup.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(ElementGroup.class, updatedGroup.getId());
        }
        return elementGroupRepository.saveAndFlush(updatedGroup);
    }

    @Transactional
    public void delete(Integer id){
        elementGroupRepository.deleteById(id);
    }

    public List<ElementGroupSummary> getGroupsStatistic(){
        return elementGroupRepository.getGroupStatistic();
    }
}
