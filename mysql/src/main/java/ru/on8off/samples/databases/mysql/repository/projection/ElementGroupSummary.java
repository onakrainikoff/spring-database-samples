package ru.on8off.samples.databases.mysql.repository.projection;

import ru.on8off.samples.databases.mysql.repository.entity.ElementGroupType;

public record ElementGroupSummary(
        ElementGroupType type,
        Long id,
        String name,
        Long elementCount
) {}
