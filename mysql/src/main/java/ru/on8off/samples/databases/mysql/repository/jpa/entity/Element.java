package ru.on8off.samples.databases.mysql.repository.jpa.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;


@Entity
@Table(name = "elements")
@Getter
@Setter @NoArgsConstructor @AllArgsConstructor
public class Element extends BaseEntity<Integer> {

    @Column(name = "name", nullable = false)
    private String name;

    @Basic(optional = false)
    @ManyToOne(targetEntity = ElementGroup.class)
    @JoinColumn(name = "element_group")
    private ElementGroup elementGroup;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "json", nullable = false)
    private JsonNode metadata = JsonNodeFactory.instance.objectNode();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "tags", columnDefinition = "json", nullable = false)
    private String[] tags = new String[]{};

    public Element(String name, ElementGroup elementGroup) {
        this.name = name;
        this.elementGroup = elementGroup;
    }


}
