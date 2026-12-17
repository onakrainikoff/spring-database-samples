package ru.on8off.samples.databases.postgresql.repository.projection;

import ru.on8off.samples.databases.postgresql.repository.entity.ElementGroup;

public record ElementGroupSummary(
        ElementGroup.Type type,
        Long id,
        String name,
        Long elementCount
) {}
