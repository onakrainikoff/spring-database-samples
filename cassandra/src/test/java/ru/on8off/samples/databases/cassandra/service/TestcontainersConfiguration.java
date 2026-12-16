package ru.on8off.samples.databases.cassandra.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.cassandra.CassandraContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @Profile("cassandra-container")
    @ServiceConnection
    public CassandraContainer postgresContainer(@Value("${testcontainers.cassandra.image}") String image) {
        return new CassandraContainer(DockerImageName.parse(image));
    }

    @Bean
    @Profile("cassandra-container")
    public DynamicPropertyRegistrar cassandraFlywayProperties(CassandraContainer cassandra) {
        return registry -> {
            String host = cassandra.getHost();
            Integer port = cassandra.getMappedPort(9042);

            registry.add("spring.flyway.url", () ->
                    "jdbc:cassandra://%s:%d?localdatacenter=datacenter1".formatted(host, port)
            );
            registry.add("spring.flyway.placeholders.replication_factor", () -> "1");
        };
    }
}
