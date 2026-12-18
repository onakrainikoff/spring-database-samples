package ru.on8off.samples.databases.mongodb.repository;

import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.mongodb.repository.entity.ElementGroup;
import ru.on8off.samples.databases.mongodb.repository.projection.ElementGroupSummary;

import java.util.List;
import java.util.Optional;

@Repository
public interface ElementGroupRepository extends MongoRepository<ElementGroup, String> {
    Optional<ElementGroup> findByName(String name);
    List<ElementGroup> findAllByType(ElementGroup.Type type);

    @Query("?0")
    Page<ElementGroup> findAllByFilter(Document filterDocument, Pageable pageable);

    @Aggregation(pipeline = {
            "{ '$lookup': { 'from': 'elements', 'localField': '_id', 'foreignField': 'elementGroup', 'as': 'el' } }",
            "{ '$unwind': { 'path': '$el', 'preserveNullAndEmptyArrays': true } }",
            "{ '$group': { " +
                    "'_id': { 'type': '$type', 'name': '$name', 'id': '$_id' }, " +
                    "'elementCount': { '$sum': { '$cond': [ { '$ifNull': ['$el', false] }, 1, 0 ] } } " +
                    "} }",
            "{ '$project': { " +
                    "'_id': 0, " +
                    "'type': '$_id.type', " +
                    "'id': { '$toString': '$_id.id' }, " +
                    "'name': '$_id.name', " +
                    "'elementCount': 1 " +
                    "} }",
            "{ '$sort': { 'type': 1, 'name': 1, 'id': 1 } }"
    })
    List<ElementGroupSummary> getGroupStatistic();
}
