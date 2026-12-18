package ru.on8off.samples.databases.sqlite.repository.entity;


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
@Getter
@Setter @NoArgsConstructor @AllArgsConstructor
public class Element extends BaseEntity {

    @Column(name = "name", nullable = false, length = 500)
    private String name;

    @Basic(optional = false)
    @ManyToOne(targetEntity = ElementGroup.class)
    @JoinColumn(name = "element_group")
    private ElementGroup elementGroup;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "text", nullable = false)
    private ObjectNode metadata = JsonNodeFactory.instance.objectNode();

    public Element(String name, ElementGroup elementGroup) {
        this.name = name;
        this.elementGroup = elementGroup;
    }


}
