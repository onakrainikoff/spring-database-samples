package ru.on8off.samples.databases.mongodb.repository;

import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import ru.on8off.samples.databases.mongodb.repository.entity.Element;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementItem;

import java.util.List;
import java.util.Set;


public interface ElementRepository extends MongoRepository<Element, String> {
    List<Element> findElementsByName(String name);
    List<Element> findElementsByElementGroupId(String elementGroupId);

    @Query("?0")
    Page<Element> findAllByFilter(Document filterDocument, Pageable pageable);

    @Aggregation(pipeline = {
            "{ '$match': { '_id': ?0 } }",
            "{ '$unwind': '$items' }",
            "{ '$replaceRoot': { 'newRoot': '$items' } }"
    })
    Set<ElementItem> findAllItemsByElementId(String elementId);

    @Query("{ '_id': ?0, 'items.code': { '$ne': ?1 } }")
    @Update("{ '$push': { 'items': ?1 }, '$currentDate': { 'updatedAt': true }, '$inc': { 'version': 1 } }")
    long addItem(String elementId, ElementItem newItem);

    @Query("{ '_id': ?0 }")
    @Update("{ '$pull': { 'items': { 'code': ?1 } }, '$currentDate': { 'updatedAt': true }, '$inc': { 'version': 1 } }")
    long deleteItemByCode(String elementId, String itemCode);

    @Query("{ '_id': ?0, 'items.code': ?1 }")
    @Update("{ '$set': { 'items.$.name': ?2}, '$currentDate': { 'updatedAt': true }, '$inc': { 'version': 1 } }")
    long updateItem(String elementId, String itemCode, String newItemName);
}
