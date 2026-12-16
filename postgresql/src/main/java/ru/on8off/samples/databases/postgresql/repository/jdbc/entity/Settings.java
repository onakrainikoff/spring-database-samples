package ru.on8off.samples.databases.postgresql.repository.jdbc.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.jdbc.core.RowMapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


@Getter @Setter
public class Settings {
    private Long id;
    private Instant createdAt ;
    private Instant updatedAt;
    private Map<String, String> properties = new HashMap<>();

    public Settings() {}


    public Settings(Map<String, String> properties) {
        this.properties = properties;
    }
    @SuppressWarnings("unchecked")
    public static final RowMapper<Settings> ROW_MAPPER = (rs, rowNum) -> {
        Settings settings = new Settings();
        settings.setId(rs.getLong("id"));

        OffsetDateTime createdAt = rs.getObject("created_at", OffsetDateTime.class);
        if (createdAt != null) {
            settings.setCreatedAt(createdAt.toInstant());
        }

        OffsetDateTime updatedAt = rs.getObject("updated_at", OffsetDateTime.class);
        if (updatedAt != null) {
            settings.setUpdatedAt(updatedAt.toInstant());
        }
        Object propertiesObject = rs.getObject("properties");
        if (propertiesObject != null) {
            settings.setProperties((Map<String, String>) propertiesObject);
        }
        return settings;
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
        Settings settings = (Settings) o;
        return Objects.equals(id, settings.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
