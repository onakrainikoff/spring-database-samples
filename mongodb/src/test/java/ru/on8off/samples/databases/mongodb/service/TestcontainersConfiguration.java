package ru.on8off.samples.databases.mongodb.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;


@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @Profile("mongodb-container")
    @ServiceConnection
    public MongoDBContainer mongoDBContainer(@Value("${testcontainers.mongodb.image}") String image) {
        return new MongoDBContainer(DockerImageName.parse(image))
                .withReplicaSet();
    }
}
