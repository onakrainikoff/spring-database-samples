package ru.on8off.samples.databases.postgresql.repository.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Arrays;


@Entity
@Table(name = "element_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ElementGroup extends BaseEntity<Long> {

    @Column(name = "name", nullable = false)
    private String name;


    @Column(name = "type", nullable = false)
    private Type type;


    @Getter
    public enum Type {
        TYPE1(1),
        TYPE2(2);

        private int id;

        Type(int id) {
            this.id = id;
        }

        public static Type valueOf(Integer id){
            if (id == null) {
                return null;
            }
            return Arrays.stream(values())
                    .filter(type -> type.id == id)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown ElementGroupType id: " + id));
        }
    }
}
