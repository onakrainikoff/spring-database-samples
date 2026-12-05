package ru.on8off.samples.databases.redis.repository.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;


@Getter @Setter @NoArgsConstructor @ToString
@RedisHash("${spring.application.name}:hash:settings")
public class Settings {
    @Id
    private String id;
    private Instant createdAt = Instant.now();
    private Instant updatedAt;
    @TimeToLive
    private Long ttl;

    private Map<String, String> properties = new HashMap<>();

    public Settings(String id, Map<String, String> properties) {
        this.id = id;
        this.properties = properties;
    }

    public Settings(String id, Map<String, String> properties, Long ttlSec) {
        this.id = id;
        this.properties = properties;
        this.ttl = ttlSec;
    }
}
