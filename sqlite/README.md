# SQLite

This project demonstrates examples of working with SQLite in Spring Boot.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data JPA**
- **SQLite 3.54**
- **Java 25**

## Features demonstrated

- Working with `JpaRepositories`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/ElementGroup.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/sqlite/service/ElementGroupService.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/Element.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/sqlite/service/ElementService.java)
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing by `Spring Data`:
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/BaseEntity.java)
- Optimistic locking with `@Version` managed by `Spring Data`:
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/BaseEntity.java)
- Storing `Map`, `List`, `JsonNode` fields:
  - [Element.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/Element.java)
- Working with `Projections`:
  - [ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/projections/ElementGroupSummary.java)
- Implements storing KeyValues:
  - [KeyValues](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/KeyValue.java)
  - [KeyValueRepository.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/KeyValueRepository.java)
  - [KeyValueService.java](src/main/java/ru/on8off/samples/databases/sqlite/service/KeyValueService.java)
  - [KeyValueClenUpService.java](src/main/java/ru/on8off/samples/databases/sqlite/service/KeyValueClenUpService.java)
- Implements storing Counters:
  - [Counter.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/entity/Counter.java)
  - [CounterRepository.java](src/main/java/ru/on8off/samples/databases/sqlite/repository/CounterRepository.java)
  - [CounterService.java](src/main/java/ru/on8off/samples/databases/sqlite/service/CounterService.java)
- Implements `read/write` performance optimization:
  - [SQLiteJPAConfiguration.java](src/main/java/ru/on8off/samples/databases/sqlite/configuration/SQLiteJPAConfiguration.java)
- Using `Flyway` migrations:
  - `src/main/resources/db/migration`

