package ru.on8off.samples.databases.redis.repository.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.util.ClassUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (ClassUtils.getUserClass(this) != ClassUtils.getUserClass(o)) return false;
        Settings that = (Settings) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return ClassUtils.getUserClass(this).hashCode();
    }
}
