package ru.on8off.samples.databases.postgresql.repository.jdbc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.postgresql.repository.jdbc.entity.Settings;

@Repository
public class SettingsRepository {
    @Autowired
    private JdbcClient jdbcClient;

    public Settings create(Settings settings) {
        String sql = """
                INSERT INTO settings (properties)
                VALUES (:properties)
                RETURNING id, created_at, updated_at, properties
                """;

        return jdbcClient.sql(sql)
                .param("properties", settings.getProperties())
                .query(Settings.ROW_MAPPER)
                .optional().orElse(null);
    }


    public Settings get(Long id) {
        String sql = "SELECT id, created_at, updated_at, properties FROM settings WHERE id = :id";

        return jdbcClient.sql(sql)
                .param("id", id)
                .query(Settings.ROW_MAPPER)
                .optional().orElse(null);
    }

    public Settings getForUpdate(Long id) {
        String sql = """
            SELECT id, created_at, updated_at, properties
            FROM settings
            WHERE id = :id
            FOR UPDATE
            """;
        return jdbcClient.sql(sql)
                .param("id", id)
                .query(Settings.ROW_MAPPER)
                .optional().orElse(null);
    }

    public Settings update(Settings settings) {
        String sql = """
                UPDATE settings
                SET properties = :properties
                WHERE id = :id
                RETURNING id, created_at, updated_at, properties
                """;

        return jdbcClient.sql(sql)
                .param("id", settings.getId())
                .param("properties", settings.getProperties())
                .query(Settings.ROW_MAPPER)
                .optional().orElse(null);
    }


    public boolean delete(Long id) {
        String sql = "DELETE FROM settings WHERE id = :id";

        int rowsAffected = jdbcClient.sql(sql)
                .param("id", id)
                .update();

        return rowsAffected > 0;
    }
}
