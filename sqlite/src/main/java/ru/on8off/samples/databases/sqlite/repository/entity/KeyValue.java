package ru.on8off.samples.databases.sqlite.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "key_values")
@NoArgsConstructor
@Getter @Setter
public class KeyValue {
    @Id
    @Column(name = "key", nullable = false, updatable = false, length = 255)
    private String key;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, secondPrecision = 3)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, secondPrecision = 3)
    private Instant updatedAt;

    @Column(name = "expires_at", secondPrecision = 3)
    private Instant expiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "value", columnDefinition = "text", nullable = false)
    private JsonNode value = JsonNodeFactory.instance.objectNode();


    public KeyValue(String key, JsonNode value, Instant expiresAt) {
        this.key = key;
        this.value = value;
        this.expiresAt = expiresAt;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "key=" + key +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        KeyValue counter = (KeyValue) o;
        return Objects.equals(key, counter.key);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key);
    }
}
