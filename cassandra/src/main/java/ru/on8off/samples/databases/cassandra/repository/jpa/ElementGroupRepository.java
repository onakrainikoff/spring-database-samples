package ru.on8off.samples.databases.cassandra.repository.jpa;

import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.cassandra.repository.jpa.entity.ElementGroup;

import java.util.UUID;

@Repository
public interface ElementGroupRepository extends CassandraRepository<ElementGroup, UUID> {
    @Query("SELECT id FROM element_groups")
    Slice<IdOnly> findAllIds(Pageable pageable);

    public interface IdOnly {
        UUID getId();
    }
}
