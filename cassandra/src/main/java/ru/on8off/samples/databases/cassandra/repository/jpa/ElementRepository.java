package ru.on8off.samples.databases.cassandra.repository.jpa;

import org.springframework.data.cassandra.core.mapping.MapId;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.Element;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface ElementRepository  extends CassandraRepository<Element, MapId> {

    Slice<Element> findAllByElementGroupId(UUID elementGroupId, Pageable pageable);

    @Query("SELECT * FROM elements WHERE element_group_id = :groupId AND id >= minTimeuuid(:from) AND id <= maxTimeuuid(:to)")
    Slice<Element> findAllByGroupAndCreatedAtRange(UUID groupId, Instant from, Instant to, Pageable pageable);

    @Query("SELECT * FROM elements WHERE element_group_id = :groupId AND updated_at >= :from AND updated_at <= :to")
    Slice<Element> findAllByGroupAndUpdatedAtRange(UUID groupId, Instant from, Instant to, Pageable pageable);

}
