package ru.on8off.samples.databases.mysql.repository.jpa.projections;

import ru.on8off.samples.databases.mysql.repository.jpa.entity.ElementGroupType;

public record ElementGroupSummary(
        ElementGroupType type,
        Integer id,
        String name,
        Long elementCount
) {}
