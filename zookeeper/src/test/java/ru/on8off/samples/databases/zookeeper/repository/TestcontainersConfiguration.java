package ru.on8off.samples.databases.zookeeper.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;


@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Profile("zookeeper-container")
    @Bean
    public GenericContainer<?> zookeeperContainer(@Value("${testcontainers.zookeeper.image}") String image) {
        return new GenericContainer<>(DockerImageName.parse(image))
                .withExposedPorts(2181)
                .withEnv("ZOO_4LW_COMMANDS_WHITELIST", "ruok,stat")
                .waitingFor(Wait.forListeningPort());
    }

    @Profile("zookeeper-container")
    @Bean
    public DynamicPropertyRegistrar zookeeperPropertiesRegistrar(GenericContainer<?> zookeeperContainer) {
        return registry -> {
            registry.add("zookeeper.connect-string", () ->
                    zookeeperContainer.getHost() + ":" + zookeeperContainer.getMappedPort(2181)
            );
        };
    }
}
