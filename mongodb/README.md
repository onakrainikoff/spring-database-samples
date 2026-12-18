# MongoDB

This project demonstrates examples of working with MongoDB in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data Mongodb 4.x**
- **Spring Filter**
- **Flamingock**
- **MongoDB 8**
- **Java 25**

## Features demonstrated

- Working with `MongoRepository`:
  - [ElementGroup.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/ElementGroup.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/ElementGroupRepository.java)
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/mongodb/service/ElementGroupService.java)
  - [Element.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/Element.java)
  - [ElementRepository.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/ElementRepository.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/mongodb/service/ElementService.java)
- Automatic population `createdAt` and `updatedAt` timestamp fields of record with managing by `Spring Data Mongodb`:
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/BaseEntity.java)
- Optimistic locking with `@Version` managed by `Spring Data Mongodb`:
  - [BaseEntity.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/BaseEntity.java)
- Storing `Map`, `List`, `JsonNode` fields:
  - [Element.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/Element.java)
- Working with `@DocumentReference`:
  - [Element.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/Element.java)
- Working with `Embedding`:
  - [ElementItem.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/entity/ElementItem.java)
- Working with `Dynamic filtering` and `Pagination`:
  - [ElementGroupService.java](src/main/java/ru/on8off/samples/databases/mongodb/service/ElementGroupService.java)
  - [ElementService.java](src/main/java/ru/on8off/samples/databases/mongodb/service/ElementService.java)
- Working with `Projections`:
  - [ElementGroupSummary.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/projection/ElementGroupSummary.java)
  - [ElementGroupRepository.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/ElementGroupRepository.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/mongodb/service/TestcontainersConfiguration.java) 
- Using `Flamingock` migrations:
  - [_0001__InitElementGroupsCollection.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/migration/_0001__InitElementGroupsCollection.java)
  - [_0002__InitElementsCollection.java](src/main/java/ru/on8off/samples/databases/mongodb/repository/migration/_0002__InitElementsCollection.java)

## Run MongoDB 8 in Docker

```bash
docker run -d \
  --name mongodb-8-local \
  -p 27017:27017 \
  -v mongodb_8_local_data:/data/db \
  mongo:8.0 --replSet rs0 --bind_ip_all

docker exec mongodb-8-local mongosh --eval 'rs.initiate({_id: "rs0", members: [{_id: 0, host: "localhost:27017"}]})'
```