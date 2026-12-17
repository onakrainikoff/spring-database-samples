package ru.on8off.samples.databases.cassandra.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.cassandra.core.convert.CassandraCustomConversions;
import ru.on8off.samples.databases.cassandra.repository.converter.ObjectNodeToStringConverter;
import ru.on8off.samples.databases.cassandra.repository.converter.StringToObjectNodeConverter;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class CassandraJsonConfig {
    @Bean
    public CassandraCustomConversions cassandraCustomConversions(ObjectMapper objectMapper) {
        return CassandraCustomConversions.create(adapter -> {
            adapter.registerConverter(new ObjectNodeToStringConverter(objectMapper));
            adapter.registerConverter(new StringToObjectNodeConverter(objectMapper));
        });
    }
}
