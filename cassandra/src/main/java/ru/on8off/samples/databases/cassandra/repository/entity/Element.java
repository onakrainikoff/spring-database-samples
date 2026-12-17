package ru.on8off.samples.databases.cassandra.repository.entity;


import com.datastax.oss.driver.api.core.uuid.Uuids;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.time.Instant;
import java.util.*;


@Table("elements")
@Data
@NoArgsConstructor
public class Element {

    @PrimaryKeyColumn(name = "element_group_id", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    @CassandraType(type = CassandraType.Name.TIMEUUID)
    private UUID elementGroupId;

    @PrimaryKeyColumn(name = "id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    @CassandraType(type = CassandraType.Name.TIMEUUID)
    private UUID id;

    @LastModifiedDate
    @Column("updated_at")
    private Instant updatedAt;

    @Version
    @Column("version")
    private Long version;

    @Column("name")
    private String name;

    @Column("metadata")
    private ObjectNode metadata = JsonNodeFactory.instance.objectNode();

    @Column("properties")
    private Map<String, String> properties = new HashMap<>();

    @Column("tags")
    private List<String> tags = new ArrayList<>();

    public Instant getCreatedAt() {
        return id != null ? Instant.ofEpochMilli(Uuids.unixTimestamp(id)) : null;
    }

    public Element(String name, UUID elementGroupId ) {
        this.id = Uuids.timeBased();
        this.elementGroupId = elementGroupId;
        this.name = name;
    }


}
