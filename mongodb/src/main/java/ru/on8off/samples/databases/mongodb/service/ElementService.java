package ru.on8off.samples.databases.mongodb.service;


import com.turkraft.springfilter.converter.FilterQueryConverter;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.mongodb.repository.ElementRepository;
import ru.on8off.samples.databases.mongodb.repository.entity.Element;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementItem;

import java.util.List;
import java.util.Set;

@Service
public class ElementService {
    @Autowired
    private ElementRepository elementRepository;
    @Autowired
    private FilterQueryConverter filterQueryConverter;

    public Page<Element> find(String filterString, Pageable pageable) {
        Document filterDoc = (filterString != null && !filterString.isBlank())
                ? filterQueryConverter.convertToDocument(filterString, Element.class)
                : new Document();
        return elementRepository.findAllByFilter(filterDoc, pageable);
    }


    public Element getById(String id){
        return elementRepository.findById(id).orElse(null);
    }

    public List<Element> getByName(String name){
        return elementRepository.findElementsByName(name);
    }

    public List<Element> getByGroupId(String groupId){
        return elementRepository.findElementsByElementGroupId(groupId);
    }

    @Transactional
    public Element create(Element creating) {
        if (creating.getId() != null) {
            throw new IllegalArgumentException("Entity 'id' must be null for create, but actually id=%s".formatted(creating.getId()));
        }
        if (creating.getVersion() != null) {
            throw new IllegalArgumentException("Entity 'version' must be null for create, but actually version=%s".formatted(creating.getVersion()));
        }
        return elementRepository.insert(creating);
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
    public void delete(String id){
        elementRepository.deleteById(id);
    }


    public Set<ElementItem> getItems(String id) {
        return elementRepository.findAllItemsByElementId(id);
    }

    @Transactional
    public void addItem(String id, ElementItem item) {
        elementRepository.addItem(id, item);
    }

    @Transactional
    public void updateItem(String id, String itemCode, String newItemName) {
        elementRepository.updateItem(id, itemCode, newItemName);
    }

    @Transactional
    public void deleteItem(String id, String itemCode) {
        elementRepository.deleteItemByCode(id, itemCode);
    }
}
