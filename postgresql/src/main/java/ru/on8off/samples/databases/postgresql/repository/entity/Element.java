package ru.on8off.samples.databases.postgresql.repository.entity;


import io.hypersistence.utils.hibernate.type.basic.PostgreSQLHStoreType;
import io.hypersistence.utils.hibernate.type.json.JsonNodeBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "elements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Element extends BaseEntity<Long> {

    @Column(name = "name", nullable = false)
    private String name;

    @Basic(optional = false)
    @ManyToOne(targetEntity = ElementGroup.class)
    @JoinColumn(name = "element_group")
    private ElementGroup elementGroup;

    @Type(JsonNodeBinaryType.class)
    @Column(name = "metadata", columnDefinition = "jsonb", nullable = false)
    private ObjectNode metadata = JsonNodeFactory.instance.objectNode();

    @Type(PostgreSQLHStoreType.class)
    @Column(name = "properties", columnDefinition = "hstore", nullable = false)
    private Map<String, String> properties = new HashMap<>();

    @Column(name = "tags", columnDefinition = "varchar[]", nullable = false)
    private List<String> tags = new ArrayList<>();

    public Element(String name, ElementGroup elementGroup) {
        this.name = name;
        this.elementGroup = elementGroup;
    }


}
