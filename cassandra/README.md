# Cassandra

This project demonstrates examples of working with Cassandra in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data Cassandra 4.x**
- **Cassandra 5**
- **Java 25**

## Features demonstrated

- Working with `Spring Data` (package `ru.on8off.samples.databases.cassandra.repository.jpa`); 
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing by `Spring Data` ([ElementGroup.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/jpa/entity/ElementGroup.java));
- Optimistic locking (`@Version`) managed by`Spring Data` ([ElementGroup.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/jpa/entity/ElementGroup.java));
- Working with Cassandra-specific data types: `map` and `set` ([Element.java](src/main/java/ru/on8off/samples/databases/cassandra/repository/jpa/entity/Element.java));
- Working with `Pagination` ([ElementService.java](src/main/java/ru/on8off/samples/databases/cassandra/service/ElementService.java));
- Working with `CQL` (package `ru.on8off.samples.databases.cassandra.repository.cql`);
- Using `Testcontainers` for testing ([TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/cassandra/service/TestcontainersConfiguration.java)) 
- Using `Flyway` migrations (directory `src/main/resources/db/migration`)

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