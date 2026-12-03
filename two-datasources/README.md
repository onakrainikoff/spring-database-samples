# Two DataSources

This project demonstrates examples of working with two databases at one Spring Boot application.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data JPA 4.x**
- **PostgreSQL 19, MySQL 9.7**
- **Java 25**

## Features demonstrated

- Manual configuration of `DataSource`, `EntityManager`, `TransactionManager` for each database : [PostgresDBConfiguration.java](src/main/java/ru/on8off/samples/databases/two/databases/configuration/PostgresDBConfiguration.java)  and [MysqlDBConfiguration.java](src/main/java/ru/on8off/samples/databases/two/databases/configuration/MysqlDBConfiguration.java); 
- `Flyway` migrations for each database: `src/main/resources/db/migration/postgres` and `src/main/resources/db/migration/mysql`
- `Testcontainer` for each database: [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/two/databases/service/TestcontainersConfiguration.java)