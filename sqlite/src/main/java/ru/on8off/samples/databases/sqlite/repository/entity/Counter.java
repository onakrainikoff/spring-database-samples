package ru.on8off.samples.databases.sqlite.repository.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "counters")
@NoArgsConstructor
@Getter @Setter
public class Counter {
    @Id
    @Column(name = "key", nullable = false, updatable = false, length = 255)
    private String key;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, secondPrecision = 3)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, secondPrecision = 3)
    private Instant updatedAt;

    @Column(name = "value", nullable = false)
    private Long value = 0L;


    public Counter(String key) {
        this.key = key;
    }

    public Counter(String key, Long value) {
        this.key = key;
        this.value = value;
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
        Counter counter = (Counter) o;
        return Objects.equals(key, counter.key);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key);
    }
}
