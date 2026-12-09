# ZooKeeper

This project demonstrates examples of working with ZooKeeper in Spring Boot.

## Used technologies

- **SpringBoot 4.x**
- **Spring Integration**
- **Java 25**
- **ZooKeeper 3.x**

## Features demonstrated
- Working with `distributed locks`: [LocksRepository.java](src/main/java/ru/on8off/samples/databases/zookeeper/repository/LocksRepository.java)
- Working with `leader election`: [LeaderElectionRepository.java](src/main/java/ru/on8off/samples/databases/zookeeper/repository/LeaderElectionRepository.java)
- Working with `shared Metadata`: [ProcessRepository.java](src/main/java/ru/on8off/samples/databases/zookeeper/repository/ProcessRepository.java)
- Using `Testcontainers` for testing ([TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/zookeeper/repository/TestcontainersConfiguration.java))

## Run ZooKeeper 3 in Docker

```bash 
docker run -d \
  --name zookeeper-3-local \
  --restart always \
  -p 2181:2181 \
  -v zookeeper_3_local_data:/data \
  -v zookeeper_3_local_datalog:/datalog \
  -e ZOO_4LW_COMMANDS_WHITELIST="*" \
  zookeeper:latest
```