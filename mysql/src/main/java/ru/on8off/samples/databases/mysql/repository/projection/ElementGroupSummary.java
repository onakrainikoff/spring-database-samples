package ru.on8off.samples.databases.mysql.repository.projection;

import ru.on8off.samples.databases.mysql.repository.entity.ElementGroup;

public record ElementGroupSummary(
        ElementGroup.Type type,
        Long id,
        String name,
        Long elementCount
) {}
