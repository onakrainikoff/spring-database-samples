package ru.on8off.samples.databases.sqlite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.sqlite.repository.entity.Counter;
import ru.on8off.samples.databases.sqlite.repository.entity.Element;

import java.time.Instant;


@Repository
public interface CounterRepository extends JpaRepository<Counter, String> {

    @Query(value = """
        INSERT INTO counters (key, value, created_at, updated_at)
        VALUES (:key, :delta, :now, :now)
        ON CONFLICT(key) DO UPDATE SET
            value = counters.value + excluded.value,
            updated_at = excluded.updated_at
        RETURNING *
        """, nativeQuery = true)
    Counter incrementAndGet(@Param("key") String key, @Param("delta") long delta, @Param("now") Instant now);
}
