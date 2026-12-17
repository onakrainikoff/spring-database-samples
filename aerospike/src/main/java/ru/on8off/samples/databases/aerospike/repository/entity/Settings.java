package ru.on8off.samples.databases.aerospike.repository.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.aerospike.annotation.Expiration;
import org.springframework.data.aerospike.mapping.Document;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.util.ClassUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


@Getter @Setter @NoArgsConstructor @ToString
@Document(collection = "${spring.application.name}__settings")
public class Settings {
    @Id
    private String id;
    private Instant createdAt = Instant.now();
    private Instant updatedAt;

    @Version
    private Integer version;

    @Expiration
    private Long ttl = 0L;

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
