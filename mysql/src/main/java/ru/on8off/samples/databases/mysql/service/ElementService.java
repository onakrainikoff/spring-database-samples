package ru.on8off.samples.databases.mysql.service;

import io.github.perplexhub.rsql.RSQLJPASupport;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.mysql.repository.ElementRepository;
import ru.on8off.samples.databases.mysql.repository.entity.Element;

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
    public Element getById(Long id){
        return elementRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Element> getByName(String name){
        return elementRepository.findElementsByName(name);
    }

    @Transactional
    public Element create(Element creating) {
        if (creating.getId() != null) {
            throw new IllegalArgumentException("Entity 'id' must be null for create, but actually id=%s".formatted(creating.getId()));
        }
        if (creating.getVersion() != null) {
            throw new IllegalArgumentException("Entity 'version' must be null for create, but actually version=%s".formatted(creating.getVersion()));
        }
        return elementRepository.save(creating);
    }

    @Transactional
    public Element update(Element updating) {
        if (updating.getId() == null) {
            throw new IllegalArgumentException("Entity 'id' must not be null for update");
        }
        if (updating.getVersion() == null) {
            throw new IllegalArgumentException("Entity 'version' must not be null for update");
        }
        Element current = elementRepository.findById(updating.getId())
                .orElseThrow(() -> new IllegalArgumentException("Entity with id=%s not exists".formatted(updating.getId())));
        updating.setCreatedAt(current.getCreatedAt());
        return elementRepository.save(updating);
    }

    @Transactional
    public void delete(Long id){
        elementRepository.deleteById(id);
    }
}
