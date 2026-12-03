package ru.on8off.samples.databases.sqlite.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "key_values")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@Getter @Setter
public class KeyValue {
    @Id
    @Column(name = "key", nullable = false, updatable = false, length = 255)
    private String key;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "text")
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false, columnDefinition = "text")
    private Instant updatedAt;

    @Column(name = "expires_at", columnDefinition = "text")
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
