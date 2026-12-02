package ru.on8off.samples.databases.sqlite.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.sqlite.repository.entity.KeyValue;

import java.time.Instant;
import java.util.List;

@Repository
public interface KeyValueRepository extends JpaRepository<KeyValue, String> {

    @Modifying
    @Query("""
    DELETE FROM KeyValue kv
    WHERE kv.key IN (
        SELECT sub.key FROM KeyValue sub
        WHERE sub.expiresAt IS NOT NULL AND sub.expiresAt <= :now
        ORDER BY sub.expiresAt ASC
        LIMIT :batchSize
    )
    """)
    int deleteExpiredBatch(@Param("now") Instant now, @Param("batchSize") int batchSize);
}
