package ru.on8off.samples.databases.mongodb.repository.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.util.*;


@Getter
@Setter @NoArgsConstructor @AllArgsConstructor
@Document(collection = "elements")
public class Element extends BaseEntity {
    private String name;
    @DocumentReference(lazy = true)
    private ElementGroup elementGroup;
    private ObjectNode metadata = JsonNodeFactory.instance.objectNode();
    private List<String> tags = new ArrayList<>();
    private Map<String, String> properties = new HashMap<>();
    private Set<ElementItem> items = new HashSet<>();

    public Element(String name, ElementGroup elementGroup) {
        this.name = name;
        this.elementGroup = elementGroup;
    }

    public Element(String name, ElementGroup elementGroup, Set<ElementItem> items) {
        this.name = name;
        this.elementGroup = elementGroup;
        if(items != null && !items.isEmpty()) {
            this.items.addAll(items);
        }
    }
}
