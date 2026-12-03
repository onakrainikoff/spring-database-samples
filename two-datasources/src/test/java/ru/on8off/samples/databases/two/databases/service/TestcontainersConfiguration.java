package ru.on8off.samples.databases.two.databases.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    public PostgreSQLContainer postgresContainer(@Value("${testcontainers.postgres.image}") String image) {
        return new PostgreSQLContainer(DockerImageName.parse(image))
                .withDatabaseName("db_postgres")
                .withUsername("user1")
                .withPassword("password1");
    }

    @Bean
    public MySQLContainer mysqlContainerContainer(@Value("${testcontainers.mysql.image}") String image) {
        return new MySQLContainer(DockerImageName.parse(image))
                .withCommand("--skip-log-bin")
                .withUrlParam("serverTimezone", "UTC")
                .withDatabaseName("db_mysql")
                .withUsername("user2")
                .withPassword("password2");
    }

    @Bean
    public DynamicPropertyRegistrar databasePropertiesRegistrar(PostgreSQLContainer postgres, MySQLContainer mysql) {
        return registry -> {
            registry.add("datasources.postgres.url", postgres::getJdbcUrl);
            registry.add("datasources.postgres.username", postgres::getUsername);
            registry.add("datasources.postgres.password", postgres::getPassword);

            registry.add("datasources.mysql.url", mysql::getJdbcUrl);
            registry.add("datasources.mysql.username", mysql::getUsername);
            registry.add("datasources.mysql.password", mysql::getPassword);
        };
    }
}
