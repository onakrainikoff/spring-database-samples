package ru.on8off.samples.databases.mysql.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @Profile("mysql-container")
    @ServiceConnection
    public MySQLContainer postgresContainer(@Value("${testcontainers.mysql.image}") String image) {
        return new MySQLContainer(DockerImageName.parse(image))
                .withCommand("--skip-log-bin")
                .withUrlParam("serverTimezone", "UTC");
    }
}
