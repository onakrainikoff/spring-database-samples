package ru.on8off.samples.databases.cassandra.repository.entity;

import com.datastax.oss.driver.api.core.uuid.Uuids;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("element_groups")
@Data
@NoArgsConstructor
public class ElementGroup {
    @PrimaryKey
    @CassandraType(type = CassandraType.Name.TIMEUUID)
    private UUID id;

    @LastModifiedDate
    @Column("updated_at")
    private Instant updatedAt;

    @Version
    @Column("version")
    private Long version;

    @Column("name")
    @NotBlank
    private String name;

    @Column("type")
    @NotNull
    private Type type;

    public Instant getCreatedAt() {
        return id != null ? Instant.ofEpochMilli(Uuids.unixTimestamp(id)) : null;
    }

    public ElementGroup(String name, Type type) {
        this.id = Uuids.timeBased();
        this.name = name;
        this.type = type;
    }
    public enum Type {
        TYPE1,
        TYPE2
    }
}
