package ru.on8off.samples.databases.mysql.repository.jpa.projection;

import ru.on8off.samples.databases.mysql.repository.jpa.entity.ElementGroupType;

public record ElementGroupSummary(
        ElementGroupType type,
        Long id,
        String name,
        Long elementCount
) {}
