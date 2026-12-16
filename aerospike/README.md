# Aerospike

This project demonstrates examples of working with Aerospike in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data Aerospike 4.x**
- **Spring Cache**
- **Aerospike 8**
- **Java 25**

## Features demonstrated
- Working with `AerospikeRepositories`:
  - [Settings.java](src/main/java/ru/on8off/samples/databases/aerospike/repository/entity/Settings.java)
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/aerospike/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/aerospike/service/SettingsService.java)
- Working with `key-value`: 
  - [KeyValuesRepository.java](src/main/java/ru/on8off/samples/databases/aerospike/repository/KeyValuesRepository.java)
- Working with `counters`:
  - [CountersRepository.java](src/main/java/ru/on8off/samples/databases/aerospike/repository/CountersRepository.java)
- Working with `Spring Cache` with custom adapter for Aerospike:
  - [AerospikeSpringCache.java](src/main/java/ru/on8off/samples/databases/aerospike/cache/AerospikeSpringCache.java)
  - [CacheConfiguration.java](src/main/java/ru/on8off/samples/databases/aerospike/configuration/CacheConfiguration.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/aerospike/TestcontainersConfiguration.java)

## Run Aerospike 8 in Docker

```bash
docker run -d \
  --name aerospike-8-local \
  -p 3000-3002:3000-3002 \
  -e "NAMESPACE=test" \
  -e "MEM_GB=1" \
  -e "STORAGE_GB=4" \
  -v aerospike_8_local_data:/opt/aerospike/data \
  aerospike:ce-8.2.0.2
```