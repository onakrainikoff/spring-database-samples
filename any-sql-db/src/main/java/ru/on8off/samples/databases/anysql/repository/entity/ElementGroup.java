package ru.on8off.samples.databases.anysql.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Entity
@Table(name = "element_groups", indexes = {
        @Index(name = "idx_element_groups_created_at", columnList = "created_at"),
        @Index(name = "idx_element_groups_updated_at", columnList = "updated_at"),
        @Index(name = "idx_element_groups_type", columnList = "type"),
        @Index(name = "udx_element_groups_name", columnList = "name", unique = true),
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ElementGroup extends BaseEntity<Long> {

    @Column(name = "name", nullable = false)
    private String name;


    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ElementGroupType type;


    public enum ElementGroupType {
        TYPE1,
        TYPE2
    }
}
