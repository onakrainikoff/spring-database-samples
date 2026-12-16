package ru.on8off.samples.databases.mysql.repository.jdbc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.mysql.repository.jdbc.entity.Settings;
import tools.jackson.databind.ObjectMapper;

@Repository
public class SettingsRepository {
    @Autowired
    private JdbcClient jdbcClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Settings create(Settings settings) {
        String sql = """
                INSERT INTO settings (properties)
                VALUES (:properties)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(sql)
                .param("properties", objectMapper.writeValueAsString(settings.getProperties()))
                .update(keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            return null;
        }
        String selectSql = """
            SELECT id, created_at, updated_at, properties
            FROM settings
            WHERE id = :id
            """;
        return jdbcClient.sql(selectSql)
                .param("id", key.longValue())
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
                """;

        int updatedRows = jdbcClient.sql(sql)
                .param("id", settings.getId())
                .param("properties", objectMapper.writeValueAsString(settings.getProperties()))
                .update();
        if (updatedRows == 0) {
            return null;
        }
        String selectSql = """
            SELECT id, created_at, updated_at, properties
            FROM settings
            WHERE id = :id
            """;
        return jdbcClient.sql(selectSql)
                .param("id", settings.getId())
                .query(Settings.ROW_MAPPER)
                .optional()
                .orElse(null);
    }


    public boolean delete(Long id) {
        String sql = "DELETE FROM settings WHERE id = :id";

        int rowsAffected = jdbcClient.sql(sql)
                .param("id", id)
                .update();

        return rowsAffected > 0;
    }
}
