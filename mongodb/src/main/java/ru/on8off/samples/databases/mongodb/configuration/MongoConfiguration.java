package ru.on8off.samples.databases.mongodb.configuration;

import io.flamingock.api.annotations.EnableFlamingock;
import io.flamingock.api.annotations.Stage;
import io.flamingock.internal.core.external.store.CommunityAuditStore;
import io.flamingock.store.mongodb.sync.MongoDBSyncAuditStore;
import io.flamingock.targetsystem.mongodb.springdata.MongoDBSpringDataTargetSystem;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import ru.on8off.samples.databases.mongodb.repository.converter.DocumentToObjectNodeConverter;
import ru.on8off.samples.databases.mongodb.repository.converter.ObjectNodeToDocumentConverter;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Configuration
@EnableMongoAuditing
@EnableFlamingock(
        stages = @Stage(location = "ru.on8off.samples.databases.mongodb.repository.migration")
)
public class MongoConfiguration {
    @Bean
    MongoTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
        return new MongoTransactionManager(dbFactory);
    }

    @Bean
    public MongoCustomConversions mongoCustomConversions(ObjectMapper objectMapper) {
        return new MongoCustomConversions(List.of(
                new ObjectNodeToDocumentConverter(objectMapper),
                new DocumentToObjectNodeConverter(objectMapper)
        ));
    }

    @Bean
    public MongoDBSpringDataTargetSystem mongoTargetSystem(MongoTemplate mongoTemplate) {
        return new MongoDBSpringDataTargetSystem("mongodb-primary", mongoTemplate);
    }

    @Bean
    public CommunityAuditStore auditStore(MongoDBSpringDataTargetSystem mongoTargetSystem) {
        return MongoDBSyncAuditStore.from(mongoTargetSystem);
    }
}
