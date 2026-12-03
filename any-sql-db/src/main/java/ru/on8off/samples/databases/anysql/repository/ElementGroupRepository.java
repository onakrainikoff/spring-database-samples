package ru.on8off.samples.databases.anysql.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.anysql.repository.entity.ElementGroup;
import ru.on8off.samples.databases.anysql.repository.projection.ElementGroupSummary;

import java.util.List;

@Repository
public interface ElementGroupRepository extends JpaRepository<ElementGroup, Long>, JpaSpecificationExecutor<ElementGroup> {

    ElementGroup findElementGroupByName(String name);

    @Query("select g from ElementGroup g where  g.type = :type")
    List<ElementGroup> findElementGroupsByType(@Param("type") ElementGroup.ElementGroupType elementGroupType);

    @Query("""
            SELECT
                g.type as type,
                g.id  as id,
                g.name as name,
                COUNT(e.id) as elementCount
            FROM ElementGroup g
            LEFT JOIN Element e ON e.elementGroup = g
            GROUP BY g.type, g.id, g.name
            """)
    List<ElementGroupSummary> getGroupStatistic();
}
