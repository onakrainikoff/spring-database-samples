package ru.on8off.samples.databases.mongodb.repository.projection;

import ru.on8off.samples.databases.mongodb.repository.entity.ElementGroup;

public record ElementGroupSummary(
        ElementGroup.Type type,
        String id,
        String name,
        Long elementCount
) {}
