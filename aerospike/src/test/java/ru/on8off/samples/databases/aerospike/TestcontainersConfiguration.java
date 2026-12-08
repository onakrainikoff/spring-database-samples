package ru.on8off.samples.databases.aerospike;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Profile("aerospike-container")
    @Bean(initMethod = "start", destroyMethod = "stop")
    public GenericContainer<?> aerospikeContainer(@Value("${testcontainers.aerospike.image}") String image) {
        String minimalConfig = """
            service {
                cluster-name testcontainers
            }
            network {
                service {
                    address any
                    port 3000
                }
                heartbeat {
                    mode mesh
                    port 3002
                }
                fabric {
                    port 3001
                }
            }
            namespace test {
                replication-factor 1
                default-ttl 0
                storage-engine device {
                    file /opt/aerospike/data/test.dat
                    filesize 50M
                }
            }
            """;

        return new GenericContainer<>(DockerImageName.parse(image))
                .withExposedPorts(3000)
                .withCopyToContainer(
                        org.testcontainers.images.builder.Transferable.of(minimalConfig),
                        "/etc/aerospike/aerospike.conf"
                )
                .withCommand("--config-file", "/etc/aerospike/aerospike.conf")
                .waitingFor(
                        Wait.forLogMessage(".*service ready: soon there will be cake!.*\\n", 1)
                                .withStartupTimeout(Duration.ofSeconds(30))
                );
    }

    @Bean
    public DynamicPropertyRegistrar aerospikePropertiesRegistrar(GenericContainer<?> aerospikeContainer) {
        return registry -> {
            String host = aerospikeContainer.getHost();
            Integer mappedPort = aerospikeContainer.getMappedPort(3000);
            registry.add("spring.aerospike.hosts", () -> aerospikeContainer.getHost() + ":" + aerospikeContainer.getFirstMappedPort());
        };
    }
}
