# PostgreSQL

This project demonstrates examples of working with PostgreSQL in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data JPA 4.x**
- **Spring Data JDBC 4.x**
- **RSQL JPA Specification 7.x**
- **PostgreSQL 19**
- **Java 25**

## Features demonstrated

- Working with `JpaRepositories`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/entity/ElementGroup.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/ElementGroupService.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/entity/Element.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/ElementService.java)
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing at database level: 
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/entity/BaseEntity.java)
- Optimistic locking with `@Version` managed at the database level: 
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/entity/BaseEntity.java)
- Working with PostgreSQL-specific data types such as `jsonb`, `hstore` and `array`:
  - [Element.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/entity/Element.java)
- Working with `Projections`:
  - [ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/projection/ElementGroupSummary.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/ElementGroupRepository.java)
- Working with `RSQL` Specification builder:
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/ElementGroupService.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/ElementService.java)
- Working with `Spring JdbcClient`:
  - [Settings.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/entity/Settings.java)
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/SettingsService.java)
- Pessimistic locking using `SELECT FOR UPDATE`:
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/SettingsService.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/postgresql/service/TestcontainersConfiguration.java) 
- Using `Flyway` migrations:
  - `src/main/resources/db/migration`

## Run PostgreSQL 19 in Docker

```bash
docker run -d \
  --name postgresql-19-local \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=postgres \
  -p 5432:5432 \
  -v postgresql_19_local_data:/var/lib/postgresql \
  postgres:19-alpine
```