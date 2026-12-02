package ru.on8off.samples.databases.sqlite.repository.projections;

import ru.on8off.samples.databases.sqlite.repository.entity.ElementGroup;

public record ElementGroupSummary(
        ElementGroup.ElementGroupType type,
        Long id,
        String name,
        Long elementCount
) {}
