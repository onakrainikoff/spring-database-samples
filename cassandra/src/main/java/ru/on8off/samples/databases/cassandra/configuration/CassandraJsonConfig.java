package ru.on8off.samples.databases.cassandra.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.cassandra.core.convert.CassandraCustomConversions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class CassandraJsonConfig {
    @Bean
    public CassandraCustomConversions cassandraCustomConversions(ObjectMapper objectMapper) {
        Converter<JsonNode, String> writer = new Converter<>() {
            @Override
            public String convert(JsonNode source) {
                return objectMapper.writeValueAsString(source);
            }
        };

        Converter<String, JsonNode> reader = new Converter<>() {
            @Override
            public JsonNode convert(String source) {
                return objectMapper.readTree(source);
            }
        };

        return CassandraCustomConversions.create(adapter -> {
            adapter.registerConverter(writer);
            adapter.registerConverter(reader);
        });
    }
}
