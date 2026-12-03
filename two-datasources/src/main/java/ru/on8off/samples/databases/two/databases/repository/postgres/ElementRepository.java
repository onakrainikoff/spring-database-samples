package ru.on8off.samples.databases.two.databases.repository.postgres;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.two.databases.repository.postgres.entity.Element;

import java.util.List;

@Repository
public interface ElementRepository extends JpaRepository<Element, Long>, JpaSpecificationExecutor<Element> {
    List<Element> findElementsByName(String name);
}
