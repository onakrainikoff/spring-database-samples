package ru.on8off.samples.databases.sqlite.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "element_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ElementGroup extends BaseEntity {

    @Column(name = "name", nullable = false, length = 500)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ElementGroupType type;

    public enum ElementGroupType {
        TYPE1,
        TYPE2;
    }
}
