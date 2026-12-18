package ru.on8off.samples.databases.mongodb.repository.migration;

import io.flamingock.api.annotations.Apply;
import io.flamingock.api.annotations.Change;
import io.flamingock.api.annotations.Rollback;
import io.flamingock.api.annotations.TargetSystem;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@TargetSystem(id = "mongodb-primary")
@Change(id = "init-element-groups-collection", author = "on8off", transactional = false)
public class _0001__InitElementGroupsCollection {
    private static final String COLLECTION = "element_groups";
    private static final String IDX_NAME = "idx_element_groups_name";
    private static final String IDX_TYPE = "idx_element_groups_type";

    @Apply
    public void apply(MongoTemplate mongoTemplate) {
        if (!mongoTemplate.collectionExists(COLLECTION)) {
            mongoTemplate.createCollection(COLLECTION);
        }

        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("name", Sort.Direction.ASC)
                        .named(IDX_NAME)
                        .unique()
        );

        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("type", Sort.Direction.ASC)
                        .named(IDX_TYPE)
        );
    }

    @Rollback
    public void rollback(MongoTemplate mongoTemplate) {
        if (mongoTemplate.collectionExists(COLLECTION)) {
            mongoTemplate.indexOps(COLLECTION).dropIndex(IDX_NAME);
            mongoTemplate.indexOps(COLLECTION).dropIndex(IDX_TYPE);
            mongoTemplate.dropCollection(COLLECTION);
        }
    }
}
