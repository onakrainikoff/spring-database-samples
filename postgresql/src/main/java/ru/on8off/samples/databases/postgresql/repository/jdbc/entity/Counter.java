package ru.on8off.samples.databases.postgresql.repository.jdbc.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.jdbc.core.RowMapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;


@Getter @Setter
public class Counter {
    private Long id;
    private Instant createdAt;
    private Instant updatedAt;
    private String name;
    private Long value = 0L;

    private Counter() {

    }

    public Counter(String name) {
        this.name = name;
    }

    public Counter(String name, Long value) {
        this.name = name;
        this.value = value;
    }

    public Counter(Long id, String name, Long value) {
        this.id = id;
        this.name = name;
        this.value = value;
    }

    public static final RowMapper<Counter> ROW_MAPPER = (rs, rowNum) -> {
        Counter counter = new Counter();
        counter.setId(rs.getLong("id"));

        OffsetDateTime createdAt = rs.getObject("created_at", OffsetDateTime.class);
        if (createdAt != null) {
            counter.setCreatedAt(createdAt.toInstant());
        }

        OffsetDateTime updatedAt = rs.getObject("updated_at", OffsetDateTime.class);
        if (updatedAt != null) {
            counter.setUpdatedAt(updatedAt.toInstant());
        }

        counter.setName(rs.getString("name"));
        counter.setValue(rs.getLong("value"));
        return counter;
    };

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id=" + id +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Counter counter = (Counter) o;
        return Objects.equals(id, counter.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
