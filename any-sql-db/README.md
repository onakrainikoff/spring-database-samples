# Any SQL Databases

This project demonstrates examples of working with any SQL databases in Spring Boot without using specific data types and features of particular DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data JPA 4.x**
- **RSQL JPA Specification 7.x**
- **PostgreSQL 19, MySQL 9.7, MSSQL 2025, Oracle 23, SQLite 3.54**
- **Java 25**

## Features demonstrated

- Working with `JpaRepositories` and `Hibernate`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/anysql/repository/entity/ElementGroup.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/anysql/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/anysql/service/ElementGroupService.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/anysql/repository/entity/Element.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/anysql/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/anysql/service/ElementService.java)
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing by`Hibernate`:
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/anysql/repository/entity/BaseEntity.java);
- Optimistic locking with `@Version` managed by`Hibernate`:
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/anysql/repository/entity/BaseEntity.java)
- Independent work with `JSON` and `JSON_ARRAY` types:
  - [Element.java](src/main/java/ru/on8off/samples/databases/anysql/repository/entity/Element.java);
- Working with `Projections`: 
  - [ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/anysql/repository/projection/ElementGroupSummary.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/anysql/repository/ElementGroupRepository.java)
- Working with `RSQL` Specification builder:
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/anysql/service/ElementGroupService.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/anysql/service/TestcontainersConfiguration.java)

## Run tests
For running tests with different DBs set active spring profile in [application.yaml](src/test/resources/application.yaml) 
or set `spring.profiles.active` in tests run command: 

```bash
gradle any-sql-db:clean any-sql-db:test -Dspring.profiles.active=sqlite-host # postgres-container, mysql-container, mssql-container, oracle-container
```

Profiles `*-container` use testcontainers, `*-host` use host run DBs.

## Run Databases in Docker in host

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

**MsSQL**

```bash 
docker run -d \
   --name mssql-2025-local \
  -e "ACCEPT_EULA=Y" \
  -e "MSSQL_SA_PASSWORD=StrongPass2025" \
  -p 1433:1433 \
  -v mssql_2025_local_data:/var/opt/mssql \
  mcr.microsoft.com/mssql/server:2025-latest
```

**Oracle**

```bash
docker run -d \
  --name oracle-23-local \
  -e "ORACLE_PASSWORD=StrongPass20252025" \
  -e "APP_USER=app_user" \
  -e "APP_USER_PASSWORD=StrongPass2025" \
  -p 1521:1521 \
  -v oracle_23_local_data:/opt/oracle/oradata \
  gvenzl/oracle-free:23.4-slim-faststart
```