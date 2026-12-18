package ru.on8off.samples.databases.mongodb.repository.migration;

import io.flamingock.api.annotations.Apply;
import io.flamingock.api.annotations.Change;
import io.flamingock.api.annotations.Rollback;
import io.flamingock.api.annotations.TargetSystem;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@TargetSystem(id = "mongodb-primary")
@Change(id = "init-elements-collection", author = "on8off", transactional = false)
public class _0002__InitElementsCollection {
    private static final String COLLECTION = "elements";
    private static final String IDX_GROUP = "idx_elements_group";
    private static final String IDX_NAME = "idx_elements_name";
    private static final String IDX_TAGS = "idx_elements_tags";
    private static final String IDX_PROPERTIES_WILDCARD = "idx_elements_properties_wildcard";
    private static final String IDX_METADATA_WILDCARD = "idx_elements_metadata_wildcard";

    @Apply
    public void apply(MongoTemplate mongoTemplate) {
        if (!mongoTemplate.collectionExists(COLLECTION)) {
            mongoTemplate.createCollection(COLLECTION);
        }

        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("elementGroup", Sort.Direction.ASC)
                        .named(IDX_GROUP)
        );
        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("name", Sort.Direction.ASC)
                        .named(IDX_NAME)
        );

        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("tags", Sort.Direction.ASC)
                        .named(IDX_TAGS)
        );

        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("properties.$**", Sort.Direction.ASC)
                        .named(IDX_PROPERTIES_WILDCARD)
        );

        mongoTemplate.indexOps(COLLECTION).createIndex(
                new Index()
                        .on("metadata.$**", Sort.Direction.ASC)
                        .named(IDX_METADATA_WILDCARD)
        );
    }

    @Rollback
    public void rollback(MongoTemplate mongoTemplate) {
        if (mongoTemplate.collectionExists(COLLECTION)) {
            mongoTemplate.indexOps(COLLECTION).dropIndex(IDX_GROUP);
            mongoTemplate.indexOps(COLLECTION).dropIndex(IDX_TAGS);
            mongoTemplate.indexOps(COLLECTION).dropIndex(IDX_PROPERTIES_WILDCARD);
            mongoTemplate.indexOps(COLLECTION).dropIndex(IDX_METADATA_WILDCARD);
            mongoTemplate.dropCollection(COLLECTION);
        }
    }
}
