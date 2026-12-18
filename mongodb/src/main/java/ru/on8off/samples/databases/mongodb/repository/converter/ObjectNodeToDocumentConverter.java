package ru.on8off.samples.databases.mongodb.repository.converter;

import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.Map;

public class ObjectNodeToDocumentConverter implements Converter<ObjectNode, Document> {
    private final ObjectMapper objectMapper;

    public ObjectNodeToDocumentConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Document convert(ObjectNode source) {
        if (source == null) {
            return new Document();
        } else {
            return new Document(objectMapper.convertValue(source, Map.class));
        }
    }
}
