package ru.on8off.samples.databases.sqlite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.sqlite.repository.entity.KeyValue;

import java.util.List;

@Repository
public interface KeyValueRepository extends JpaRepository<KeyValue, String> {

    @Modifying
    @Query(value = """
        DELETE FROM key_values
        WHERE key IN (
            SELECT key FROM key_values
            WHERE expires_at IS NOT NULL AND expires_at <= :now
            LIMIT :batchSize
        )
        """, nativeQuery = true)
    int deleteExpiredBatch(@Param("now") long now, @Param("batchSize") int batchSize);
}
