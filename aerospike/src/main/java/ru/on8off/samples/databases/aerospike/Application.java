package ru.on8off.samples.databases.aerospike;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.aerospike.repository.config.EnableAerospikeRepositories;

@SpringBootApplication
@EnableAerospikeRepositories(basePackages = "ru.on8off.samples.databases.aerospike.repository")
public class Application {
    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
