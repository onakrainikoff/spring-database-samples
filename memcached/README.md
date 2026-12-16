# Memcached

This project demonstrates examples of working with Memcached in Spring Boot.

## Used technologies

- **SpringBoot 4.x**
- **Spring Cache**
- **Java 25**
- **Memcached 1.6**

## Features demonstrated
- Working with `key-value`:
  - [KeyValuesRepository.java](src/main/java/ru/on8off/samples/databases/memcached/repository/KeyValuesRepository.java)
- Working with `Spring Cache` with custom adapter for memcached:
  - [MemcachedSpringCache.java](src/main/java/ru/on8off/samples/databases/memcached/cache/MemcachedSpringCache.java)
  - [CacheConfiguration.java](src/main/java/ru/on8off/samples/databases/memcached/configuration/CacheConfiguration.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/memcached/TestcontainersConfiguration.java)

## Run Memcached 1.6 in Docker

```bash 
docker run -d \
  --name memcached-1.6-local \
  -p 11211:11211 \
  memcached:1.6-alpine \
  memcached
```