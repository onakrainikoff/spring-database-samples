package ru.on8off.samples.databases.postgresql.repository.jpa.projection;

import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroupType;

public record ElementGroupSummary(
        ElementGroupType type,
        Long id,
        String name,
        Long elementCount
) {}
