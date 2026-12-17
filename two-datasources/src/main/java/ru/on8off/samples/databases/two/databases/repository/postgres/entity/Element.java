package ru.on8off.samples.databases.two.databases.repository.postgres.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

@Entity
@Table(name = "elements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Element extends BaseEntity<Long> {

    @Column(name = "name", nullable = false)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", nullable = false)
    private ObjectNode metadata = JsonNodeFactory.instance.objectNode();

    public Element(String name) {
        this.name = name;
    }

}
