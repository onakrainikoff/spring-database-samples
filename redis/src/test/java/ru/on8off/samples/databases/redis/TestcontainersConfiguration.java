package ru.on8off.samples.databases.redis;

import com.redis.testcontainers.RedisContainer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @Profile("redis-container")
    @ServiceConnection
    public RedisContainer postgresContainer(@Value("${testcontainers.redis.image}") String image) {
        return new RedisContainer (DockerImageName.parse(image));
    }
}
