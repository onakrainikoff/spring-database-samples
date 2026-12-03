# SQLite

This project demonstrates examples of working with SQLite in Spring Boot.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data JPA 4.x**
- **SQLite 3.54**
- **Java 25**

## Features demonstrated

- Working with `Spring Data JPA` (package `ru.on8off.samples.databases.sqlite.repository`); 
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing by Hibernate ([BaseEntity.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/BaseEntity.java));
- Optimistic locking (`@Version`) managed by Hibernate ([BaseEntity.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/BaseEntity.java));
- Working with `json` type ([Element.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/Element.java));
- Working with `Projections` ([ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/projections/ElementGroupSummary.java));
- Implements [KeyValues](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/KeyValue.java) and [Counters](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/Counter.java) storing;
- Implements `read/write` performance optimization [SQLiteJPAConfiguration.java](src/main/java/ru/on8off/samples/databases/sqlite/configuration/SQLiteJPAConfiguration.java)
- Using `Flyway` migrations (directory `src/main/resources/db/migration`)

