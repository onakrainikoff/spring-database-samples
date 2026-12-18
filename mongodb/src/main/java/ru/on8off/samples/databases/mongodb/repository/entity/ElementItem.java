package ru.on8off.samples.databases.mongodb.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ElementItem {
    @EqualsAndHashCode.Include
    private String code;
    private String name;
}
