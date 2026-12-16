package ru.on8off.samples.databases.postgresql.repository.projection;

import ru.on8off.samples.databases.postgresql.repository.entity.ElementGroupType;

public record ElementGroupSummary(
        ElementGroupType type,
        Long id,
        String name,
        Long elementCount
) {}
