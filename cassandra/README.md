# Cassandra

This project demonstrates examples of working with Cassandra in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data Cassandra 4.x**
- **Cassandra 5**
- **Java 25**

## Features demonstrated

- Working with `CassandraRepositories`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/ElementGroup.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/cassandra/service/ElementGroupService.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/Element.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/cassandra/service/ElementService.java)
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing by `Spring Data Cassandra`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/ElementGroup.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/Element.java)
- Optimistic locking with `@Version` managed by `Spring Data Cassandra`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/ElementGroup.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/Element.java)
- Working with Cassandra-specific data types: `map` and `set`:
  - [Element.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/Element.java)
- Working with `Pagination`:
  - [PagedRequest.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/PagedRequest.java)
  - [PagedResult.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/PagedResult.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/cassandra/service/ElementGroupService.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/cassandra/service/ElementService.java)
- Working with `CQL`:
  - [Settings.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/entity/Settings.java)
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/cassandra/service/SettingsService.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/cassandra/service/TestcontainersConfiguration.java) 
- Using `Flyway` migrations:
  - `src/main/resources/db/migration`

## Run Cassandra 5 one-node in Docker

```bash
docker run -d \
  --name cassandra-5-local \
  -p 9042:9042 \
  -e CASSANDRA_CLUSTER_NAME=LocalSingleCluster \
  -e MAX_HEAP_SIZE=1G \
  -e HEAP_NEWSIZE=256M \
  -v cassandra_5_local_data:/var/lib/cassandra \
  cassandra:5.0
```


## Run Cassandra 5 cluster in Docker
```
docker compose up -d
```