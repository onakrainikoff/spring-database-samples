package ru.on8off.samples.databases.cassandra.repository.converter;

import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public class StringToObjectNodeConverter implements Converter<String, ObjectNode> {
    private final ObjectMapper objectMapper;

    public StringToObjectNodeConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public @Nullable ObjectNode convert(String source) {
        if (source == null || source.isBlank()) {
            return objectMapper.createObjectNode();
        } else {
            return objectMapper.readTree(source).asObject();
        }
    }
}
