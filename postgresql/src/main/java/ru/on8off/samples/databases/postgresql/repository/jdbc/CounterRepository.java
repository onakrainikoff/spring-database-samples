package ru.on8off.samples.databases.postgresql.repository.jdbc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.postgresql.repository.jdbc.entity.Counter;

@Repository
public class CounterRepository {
    @Autowired
    private JdbcClient jdbcClient;

    public Counter create(String name, Long initialValue) {
        String sql = """
                INSERT INTO counters (name, value)
                VALUES (:name, :value)
                RETURNING id, created_at, updated_at, name, value
                """;

        return jdbcClient.sql(sql)
                .param("name", name)
                .param("value", initialValue != null ? initialValue : 0L)
                .query(Counter.ROW_MAPPER)
                .optional().orElse(null);
    }


    public Counter get(Integer id) {
        String sql = "SELECT id, created_at, updated_at, name, value FROM counters WHERE id = :id";

        return jdbcClient.sql(sql)
                .param("id", id)
                .query(Counter.ROW_MAPPER)
                .optional().orElse(null);
    }

    public Counter getForUpdate(Integer id) {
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

    public Counter update(Integer id, String name, Long value) {
        String sql = """
                UPDATE counters
                SET name = :name, value = :value
                WHERE id = :id
                RETURNING id, created_at, updated_at, name, value
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("name", name)
                .param("value", value)
                .query(Counter.ROW_MAPPER)
                .optional().orElse(null);
    }


    public Long increment(Integer id, long delta) {
        String sql = """
                UPDATE counters
                SET value = value + :delta
                WHERE id = :id
                RETURNING value
                """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .param("delta", delta)
                .query(Long.class)
                .optional().orElse(null);
    }


    public boolean delete(Integer id) {
        String sql = "DELETE FROM counters WHERE id = :id";

        int rowsAffected = jdbcClient.sql(sql)
                .param("id", id)
                .update();

        return rowsAffected > 0;
    }
}
