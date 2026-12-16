package ru.on8off.samples.databases.cassandra.configuration;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.cassandra.autoconfigure.CqlSessionBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.flyway.autoconfigure.FlywayProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;


@Configuration
@EnableConfigurationProperties(FlywayProperties.class)
public class FlywayConfiguration {

    @Bean(initMethod = "migrate")
    public Flyway flyway(FlywayProperties props) {
        Map<String, String> config = new HashMap<>();
        config.put("flyway.url", props.getUrl());

        if (props.getUser() != null) {
            config.put("flyway.user", props.getUser());
        }
        if (props.getPassword() != null) {
            config.put("flyway.password", props.getPassword());
        }
        if (!props.getSchemas().isEmpty()) {
            config.put("flyway.schemas", String.join(",", props.getSchemas()));
        }
        if (props.getDefaultSchema() != null) {
            config.put("flyway.defaultSchema", props.getDefaultSchema());
        }
        config.put("flyway.createSchemas", String.valueOf(props.isCreateSchemas()));
        config.put("flyway.sqlMigrationSuffixes", String.join(",", props.getSqlMigrationSuffixes()));
        config.put("flyway.locations", String.join(",", props.getLocations()));
        config.put("flyway.baselineOnMigrate", String.valueOf(props.isBaselineOnMigrate()));

        props.getPlaceholders().forEach((k, v) ->
                config.put("flyway.placeholders." + k, v)
        );

        return Flyway.configure()
                .configuration(config)
                .load();
    }

    @Bean
    public CqlSessionBuilderCustomizer flywayBeforeCassandraSession(ObjectProvider<Flyway> flywayProvider) {
        return builder -> flywayProvider.ifAvailable(Flyway::migrate);
    }

}
