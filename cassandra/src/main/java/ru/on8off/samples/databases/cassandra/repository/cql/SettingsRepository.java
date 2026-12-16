package ru.on8off.samples.databases.cassandra.repository.cql;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.BoundStatement;
import com.datastax.oss.driver.api.core.cql.ResultSet;
import com.datastax.oss.driver.api.core.cql.Row;
import com.datastax.oss.driver.api.core.uuid.Uuids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.cassandra.repository.cql.entity.Settings;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Repository
public class SettingsRepository {
    @Autowired
    private CqlSession cqlSession;

    public Settings create(Settings settings) {
        if (settings.getId() == null) {
            settings.setId(Uuids.timeBased());
        }
        settings.setUpdatedAt(Instant.now());

        BoundStatement statement = cqlSession.prepare(
                "INSERT INTO settings (id, updated_at, properties) VALUES (?, ?, ?)  IF NOT EXISTS"
        ).bind(
                settings.getId(),
                settings.getUpdatedAt(),
                settings.getProperties()
        );
        ResultSet rs = cqlSession.execute(statement);
        return rs.wasApplied() ? settings : null;
    }

    public Settings get(UUID id) {
        BoundStatement statement = cqlSession.prepare(
                "SELECT id, updated_at, properties FROM settings WHERE id = ?"
        ).bind(id);
        ResultSet rs = cqlSession.execute(statement);
        Row row = rs.one();
        return row != null ? mapRow(row) : null;
    }

    public Settings update(Settings settings) {
        if (settings.getId() == null) {
            throw new IllegalArgumentException("Cannot update Settings with null id");
        }
        settings.setUpdatedAt(Instant.now());

        BoundStatement bound = cqlSession.prepare(
                "UPDATE settings SET updated_at = ?, properties = ? WHERE id = ? IF EXISTS"
        ).bind(
                settings.getUpdatedAt(),
                settings.getProperties(),
                settings.getId()
        );

        ResultSet rs = cqlSession.execute(bound);
        return rs.wasApplied() ? settings : null;
    }

    public void delete(UUID id) {
        BoundStatement statement = cqlSession.prepare(
                "DELETE FROM settings WHERE id = ?"
        ).bind(id);
        cqlSession.execute(statement);
    }

    private Settings mapRow(Row row) {
        Settings settings = new Settings();
        settings.setId(row.getUuid("id"));
        settings.setUpdatedAt(row.getInstant("updated_at"));
        Map<String, String> dbProps = row.getMap("properties", String.class, String.class);
        settings.setProperties(dbProps != null ? new HashMap<>(dbProps) : new HashMap<>());
        return settings;
    }
}
