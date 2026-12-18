package ru.on8off.samples.databases.mongodb.repository.entity;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "element_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ElementGroup extends BaseEntity {
    private String name;
    private Type type;

    public enum Type {
        TYPE1,
        TYPE2
    }
}
