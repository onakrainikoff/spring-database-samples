# Redis

This project demonstrates examples of working with Redis in Spring Boot using specific data types and features of this DBMS.

## Used technologies

- **SpringBoot 4.x**
- **Spring Data Redis 4.x**
- **Spring Cache**
- **Redisson 4.x**
- **Bucket4j**
- **Redis 8**
- **Java 25**

## Features demonstrated
- Working with `RedisRepositories`:
  - [Settings.java](src/main/java/ru/on8off/samples/databases/redis/repository/entity/Settings.java)
  - [SettingsRepository.java](src/main/java/ru/on8off/samples/databases/redis/repository/SettingsRepository.java)
  - [SettingsService.java](src/main/java/ru/on8off/samples/databases/redis/service/SettingsService.java)
- Working with `key-value` with JSON serialization:
  - [KeyValuesRepository.java](src/main/java/ru/on8off/samples/databases/redis/repository/KeyValuesRepository.java)
- Working with `counters`:
  - [CountersRepository.java](src/main/java/ru/on8off/samples/databases/redis/repository/CountersRepository.java)
- Working with `distributed locks`:
  - [LocksRepository.java](src/main/java/ru/on8off/samples/databases/redis/repository/LocksRepository.java)
- Working with `distributed ratelimeters`:
  - [RateLimitersRepository.java](src/main/java/ru/on8off/samples/databases/redis/repository/RateLimitersRepository.java)
- Working with `Spring Cache Redis` with customisation ttl per cache:
  - [CacheConfiguration.java](src/main/java/ru/on8off/samples/databases/redis/configuration/CacheConfiguration.java)
  - [CachedService.java](src/main/java/ru/on8off/samples/databases/redis/service/CachedService.java)
- Using `Testcontainers` for testing:
  - [TestcontainersConfiguration.java](src/test/java/ru/on8off/samples/databases/redis/TestcontainersConfiguration.java)

## Run Redis 8 in Docker

```bash
docker run -d \
  --name redis-8-local \
  -p 6379:6379 \
  -v redis_8_local_data:/data \
  redis:8-alpine \
  redis-server --requirepass my_password --appendonly yes
```