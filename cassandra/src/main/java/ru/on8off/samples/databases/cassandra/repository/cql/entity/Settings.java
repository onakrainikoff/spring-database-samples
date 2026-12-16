package ru.on8off.samples.databases.cassandra.repository.cql.entity;



import com.datastax.oss.driver.api.core.uuid.Uuids;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


@Getter @Setter @NoArgsConstructor
public class Settings {
    private UUID id;
    private Instant updatedAt;
    private Map<String, String> properties = new HashMap<>();

    public Settings(Map<String, String> properties) {
        this.id = Uuids.timeBased();
        this.properties = properties;
    }
    public Instant getCreatedAt() {
        return id != null ? Instant.ofEpochMilli(Uuids.unixTimestamp(id)) : null;
    }
}
