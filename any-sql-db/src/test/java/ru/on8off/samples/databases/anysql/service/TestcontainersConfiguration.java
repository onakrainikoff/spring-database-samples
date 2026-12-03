package ru.on8off.samples.databases.anysql.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.testcontainers.mssqlserver.MSSQLServerContainer;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.oracle.OracleContainer;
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

    @Bean
    @Profile("mysql-container")
    @ServiceConnection
    public MySQLContainer mySQLContainer(@Value("${testcontainers.mysql.image}") String image) {
        return new MySQLContainer(DockerImageName.parse(image))
                .withCommand("--skip-log-bin")
                .withUrlParam("serverTimezone", "UTC");
    }

    @Bean
    @Profile("mssql-container")
    @ServiceConnection
    public MSSQLServerContainer mssqlContainer(@Value("${testcontainers.mssql.image}") String image){
      return new MSSQLServerContainer(image)
              .acceptLicense();
    }

    @Bean
    @Profile("oracle-container")
    @ServiceConnection
    public OracleContainer oracleContainer(@Value("${testcontainers.oracle.image}") String image){
        return new OracleContainer(image);
    }
}
