package ru.on8off.samples.databases.cassandra;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.data.cassandra.config.EnableCassandraAuditing;

@SpringBootApplication (exclude = {
        DataSourceAutoConfiguration.class
})
@EnableCassandraAuditing
public class Application {
    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
