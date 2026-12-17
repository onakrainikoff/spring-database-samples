package ru.on8off.samples.databases.cassandra.repository.converter;

import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public class ObjectNodeToStringConverter implements Converter<ObjectNode, String> {
    private final ObjectMapper objectMapper;

    public ObjectNodeToStringConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public @Nullable String convert(ObjectNode source) {
        if (source == null) {
            return objectMapper.writeValueAsString(objectMapper.createObjectNode());
        } else {
            return objectMapper.writeValueAsString(source);
        }
    }
}
