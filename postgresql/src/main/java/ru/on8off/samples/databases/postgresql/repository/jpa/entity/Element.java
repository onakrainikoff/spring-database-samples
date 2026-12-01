package ru.on8off.samples.databases.postgresql.repository.jpa.entity;


import io.hypersistence.utils.hibernate.type.basic.PostgreSQLHStoreType;
import io.hypersistence.utils.hibernate.type.json.JsonNodeBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.HashMap;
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
    private JsonNode metadata = JsonNodeFactory.instance.objectNode();

    @Type(PostgreSQLHStoreType.class)
    @Column(name = "properties", columnDefinition = "hstore", nullable = false)
    private Map<String, String> properties = new HashMap<>();

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "tags", columnDefinition = "varchar[]", nullable = false)
    private String[] tags = new String[]{};

    public Element(String name, ElementGroup elementGroup) {
        this.name = name;
        this.elementGroup = elementGroup;
    }


}
