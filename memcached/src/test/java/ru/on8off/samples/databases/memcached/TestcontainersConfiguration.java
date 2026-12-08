package ru.on8off.samples.databases.memcached;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {
    @Profile("memcached-container")
    @Bean(initMethod = "start", destroyMethod = "stop")
    public GenericContainer<?> memcachedContainer(@Value("${testcontainers.memcached.image}") String image) {
        return new GenericContainer<>(DockerImageName.parse("memcached:1.6-alpine"))
                .withExposedPorts(11211);
    }

    @Bean
    public DynamicPropertyRegistrar memcachedPropertiesRegistrar(GenericContainer<?> memcachedContainer) {
        return registry -> registry.add("memcached.servers",
                () -> memcachedContainer.getHost() + ":" + memcachedContainer.getFirstMappedPort());
    }
}
