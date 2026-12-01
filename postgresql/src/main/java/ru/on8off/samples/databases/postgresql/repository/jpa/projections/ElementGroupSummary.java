package ru.on8off.samples.databases.postgresql.repository.jpa.projections;

import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroupType;

public record ElementGroupSummary(
        ElementGroupType type,
        Integer id,
        String name,
        Long elementCount
) {}
