package ru.on8off.samples.databases.mysql.repository.jdbc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.mysql.repository.jdbc.entity.Counter;

@Repository
public class CounterRepository {
    @Autowired
    private JdbcClient jdbcClient;

    public Counter create(String name, Long initialValue) {
        String insertSql = """
            INSERT INTO counters (name, value)
            VALUES (:name, :value)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql(insertSql)
                .param("name", name)
                .param("value", initialValue != null ? initialValue : 0L)
                .update(keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            return null;
        }
        String selectSql = """
            SELECT id, created_at, updated_at, name, value
            FROM counters
            WHERE id = :id
            """;
        return jdbcClient.sql(selectSql)
                .param("id", key.longValue())
                .query(Counter.ROW_MAPPER)
                .single();
    }


    public Counter get(Long id) {
        String sql = "SELECT id, created_at, updated_at, name, value FROM counters WHERE id = :id";

        return jdbcClient.sql(sql)
                .param("id", id)
                .query(Counter.ROW_MAPPER)
                .optional().orElse(null);
    }

    public Counter getForUpdate(Long id) {
        String sql = """
            SELECT id, created_at, updated_at, name, value
            FROM counters
            WHERE id = :id
            FOR UPDATE
            """;
        return jdbcClient.sql(sql)
                .param("id", id)
                .query(Counter.ROW_MAPPER)
                .optional().orElse(null);
    }

    public Counter update(Long id, String name, Long value) {
        String updateSql = """
            UPDATE counters
            SET name = :name, value = :value
            WHERE id = :id
            """;
        int updatedRows = jdbcClient.sql(updateSql)
                .param("id", id)
                .param("name", name)
                .param("value", value)
                .update();
        if (updatedRows == 0) {
            return null;
        }
        String selectSql = """
            SELECT id, created_at, updated_at, name, value
            FROM counters
            WHERE id = :id
            """;
        return jdbcClient.sql(selectSql)
                .param("id", id)
                .query(Counter.ROW_MAPPER)
                .optional()
                .orElse(null);
    }


    public Long increment(Long id, long delta) {
        String updateSql = """
            UPDATE counters
            SET value = value + :delta
            WHERE id = :id
            """;
        int updatedRows = jdbcClient.sql(updateSql)
                .param("id", id)
                .param("delta", delta)
                .update();

        if (updatedRows == 0) {
            return null;
        }
        String selectSql = """
            SELECT value
            FROM counters
            WHERE id = :id
            """;
        return jdbcClient.sql(selectSql)
                .param("id", id)
                .query(Long.class)
                .optional()
                .orElse(null);
    }


    public boolean delete(Long id) {
        String sql = "DELETE FROM counters WHERE id = :id";

        int rowsAffected = jdbcClient.sql(sql)
                .param("id", id)
                .update();

        return rowsAffected > 0;
    }
}
