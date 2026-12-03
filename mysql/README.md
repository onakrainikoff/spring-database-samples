# MySQL

This project demonstrates examples of working with MySQL in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data JPA 4.x**
- **Spring Data JDBC 4.x**
- **RSQL JPA Specification 7.x**
- **MySQL 9.7**
- **Java 25**

## Features demonstrated

- Working with `Spring Data JPA` (package `ru.on8off.samples.databases.mysql.repository.jpa`); 
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing at database level ([BaseEntity.java](src/main/java/ru/on8off/samples/databases/mysql/repository/jpa/entity/BaseEntity.java));
- Optimistic locking (`@Version`) managed at the database level ([BaseEntity.java](src/main/java/ru/on8off/samples/databases/mysql/repository/jpa/entity/BaseEntity.java));
- Working with MySQL-specific data types: `json`, `json as array` ([Element.java](src/main/java/ru/on8off/samples/databases/mysql/repository/jpa/entity/Element.java));
- Working with `Projections` ([ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/mysql/repository/jpa/projection/ElementGroupSummary.java))
- Working with `RSQL` Specification builder ([ElementGroupService.java](src/main/java/ru/on8off/samples/databases/mysql/service/ElementGroupService.java))
- Working with `Spring JdbcClient` (package `ru.on8off.samples.databases.mysql.repository.jdbc`);
- Pessimistic locking using `SELECT FOR UPDATE` ([CounterRepository.java](src/main/java/ru/on8off/samples/databases/mysql/repository/jdbc/CounterRepository.java));
- Using `Testcontainers` for testing ([TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/mysql/service/TestcontainersConfiguration.java)) 
- Using `Flyway` migrations (directory `src/main/resources/db/migration`)

## Run MySQL 9.7 in Docker

```bash
docker run -d \
  --name mysql-9-local \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=app_db \
  -p 3306:3306 \
  -v mysql_9_local_data:/var/lib/mysql \
  --restart unless-stopped \
  mysql:9.7
```