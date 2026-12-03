# Two DataSources

This project demonstrates examples of working with two databases at one Spring Boot application.

## Используются

- **SpringBoot 4.x**
- **Spring Data JPA 4.x**
- **PostgreSQL 19, MySQL 9.7**
- **Java 25**

## Features Demonstrated

- Manual configuration of `DataSource`, `EntityManager`, `TransactionManager` for each database : [PostgresDBConfiguration.java](src/main/java/ru/on8off/samples/databases/two/databases/configuration/PostgresDBConfiguration.java)  and [MysqlDBConfiguration.java](src/main/java/ru/on8off/samples/databases/two/databases/configuration/MysqlDBConfiguration.java); 
- `Flyway` migrations for each database: `src/main/resources/db/migration/postgres` and `src/main/resources/db/migration/mysql`

## Run DataBases in Docker

**PostgreSQL**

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

**MySQL**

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