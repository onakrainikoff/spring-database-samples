package ru.on8off.samples.databases.postgresql.repository.jpa.entity;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum ElementGroupType {
    TYPE1(1),
    TYPE2(2);

    private int id;

    ElementGroupType(int id) {
        this.id = id;
    }

    public static ElementGroupType valueOf(Integer id){
        if (id == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(type -> type.id == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ElementGroupType id: " + id));
    }
}
