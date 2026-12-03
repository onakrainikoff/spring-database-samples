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

- Working with `Spring Data JPA` (package `ru.on8off.samples.databases.postgresql.repository.jpa`); 
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing at database level ([BaseEntity.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/jpa/entity/BaseEntity.java));
- Optimistic locking (`@Version`) managed at the database level ([BaseEntity.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/jpa/entity/BaseEntity.java));
- Working with PostgreSQL-specific data types: `jsonb`, `hstore` and `array` ([Element.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/jpa/entity/Element.java));
- Working with `Projections` ([ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/jpa/projection/ElementGroupSummary.java))
- Working with `RSQL` Specification builder ([ElementGroupService.java](src/main/java/ru/on8off/samples/databases/postgresql/service/ElementGroupService.java))
- Working with `Spring JdbcClient` (package `ru.on8off.samples.databases.postgresql.repository.jdbc`);
- Pessimistic locking using `SELECT FOR UPDATE` ([CounterRepository.java](src/main/java/ru/on8off/samples/databases/postgresql/repository/jdbc/CounterRepository.java));
- Using `Testcontainers` for testing ([TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/postgresql/service/TestcontainersConfiguration.java)) 
- Using `Flyway` migrations (directory `src/main/resources/db/migration`)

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