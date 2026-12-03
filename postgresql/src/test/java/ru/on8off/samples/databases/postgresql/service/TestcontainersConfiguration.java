package ru.on8off.samples.databases.postgresql.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @Profile("postgres-container")
    @ServiceConnection
    public PostgreSQLContainer postgresContainer(@Value("${testcontainers.postgres.image}") String image) {
        return new PostgreSQLContainer(DockerImageName.parse(image));
    }
}
