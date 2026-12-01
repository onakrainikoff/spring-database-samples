package ru.on8off.samples.databases.postgresql.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroup;
import ru.on8off.samples.databases.postgresql.repository.jpa.entity.ElementGroupType;
import ru.on8off.samples.databases.postgresql.repository.jpa.projections.ElementGroupSummary;

import java.util.List;

@Repository
public interface ElementGroupRepository extends JpaRepository<ElementGroup, Integer>, JpaSpecificationExecutor<ElementGroup> {

    ElementGroup findElementGroupByName(String name);

    @Query("select g from ElementGroup g where  g.type = :type")
    List<ElementGroup> findElementGroupsByType(@Param("type") ElementGroupType elementGroupType);

    @Query("""
            SELECT new ru.on8off.samples.databases.postgresql.repository.jpa.projections.ElementGroupSummary(
                g.type,
                g.id,
                g.name,
                COUNT(e.id)
            )
            FROM ElementGroup g
            LEFT JOIN Element e ON e.elementGroup = g
            GROUP BY g.type, g.id, g.name
            """)
    List<ElementGroupSummary> getGroupStatistic();
}
