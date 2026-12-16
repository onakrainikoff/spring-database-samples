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

- Working with `JpaRepositories`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/mysql/repository/entity/ElementGroup.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/mysql/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/mysql/service/ElementGroupService.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/mysql/repository/entity/Element.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/mysql/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/mysql/service/ElementService.java)
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing at database level: 
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/mysql/repository/entity/BaseEntity.java)
- Optimistic locking with `@Version` managed at the database level: 
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/mysql/repository/entity/BaseEntity.java)
- Working with MySQL-specific data types: `json`, `json as array`:
  - [Element.java](src/main/java/ru/on8off/samples/databases/mysql/repository/entity/Element.java)
- Working with `Projections`:
  - [ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/mysql/repository/projection/ElementGroupSummary.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/mysql/repository/ElementGroupRepository.java)
- Working with `RSQL` Specification builder:
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/mysql/service/ElementGroupService.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/mysql/service/ElementService.java)
- Working with `Spring JdbcClient`:
  - [Settings.java](src/main/java/ru/on8off/samples/databases/mysql/repository/entity/Settings.java)
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/mysql/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/mysql/service/SettingsService.java)
- Pessimistic locking using `SELECT FOR UPDATE`:
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/mysql/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/mysql/service/SettingsService.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/mysql/service/TestcontainersConfiguration.java) 
- Using `Flyway` migrations:
  - `src/main/resources/db/migration`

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