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
import ru.on8off.samples.databases.postgresql.repository.jpa.ElementRepository;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.Element;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroup;

import java.util.List;
import java.util.Objects;

@Service
public class ElementService {
    @Autowired
    private ElementRepository elementRepository;

    @Transactional(readOnly = true)
    public Page<Element> find(String filter, Pageable pageable) {
        return find(RSQLJPASupport.toSpecification(filter), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Element> find(Specification<Element> filter, Pageable pageable) {
        return elementRepository.findAll(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Element getById(Integer id){
        return elementRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Element> getByName(String name){
        return elementRepository.findElementsByName(name);
    }

    @Transactional
    public Element create(Element newElement) {
        return elementRepository.save(newElement);
    }

    @Transactional
    public Element update(Element updatedElement) {
        Element currentElement = elementRepository.findById(updatedElement.getId())
                .orElseThrow(() -> new EntityNotFoundException("Element not found: id=" + updatedElement.getId()));
        if(!Objects.equals(currentElement.getVersion(), updatedElement.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(ElementGroup.class, updatedElement.getId());
        }
        return elementRepository.saveAndFlush(updatedElement);
    }

    @Transactional
    public void delete(Integer id){
        elementRepository.deleteById(id);
    }
}
