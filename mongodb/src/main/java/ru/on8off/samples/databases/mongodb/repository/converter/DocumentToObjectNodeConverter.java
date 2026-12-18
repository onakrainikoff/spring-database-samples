package ru.on8off.samples.databases.mongodb.repository.converter;

import org.bson.Document;
import org.springframework.core.convert.converter.Converter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

public class DocumentToObjectNodeConverter implements Converter<Document, ObjectNode> {
    private final ObjectMapper objectMapper;

    public DocumentToObjectNodeConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ObjectNode convert(Document source) {
        return objectMapper.valueToTree(source);
    }
}
