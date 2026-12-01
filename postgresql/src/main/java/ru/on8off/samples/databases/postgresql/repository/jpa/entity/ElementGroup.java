package ru.on8off.samples.databases.postgresql.repository.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "element_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ElementGroup extends BaseEntity<Integer> {

    @Column(name = "name", nullable = false)
    private String name;


    @Column(name = "type", nullable = false)
    private ElementGroupType type;
}
