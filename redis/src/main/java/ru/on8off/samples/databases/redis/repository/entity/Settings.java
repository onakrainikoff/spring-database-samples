package ru.on8off.samples.databases.redis.repository.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;


@Getter @Setter @NoArgsConstructor @ToString
public class Settings {
    private String id;
    private Instant crateAt = Instant.now();
    private Instant updatedAt;
    private Map<String, String> properties = new HashMap<>();

    public Settings(String id, Map<String, String> properties) {
        this.id = id;
        this.properties = properties;
    }
}
