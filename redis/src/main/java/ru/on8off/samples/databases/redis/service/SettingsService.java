package ru.on8off.samples.databases.redis.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.redis.repository.KeyValuesRepository;
import ru.on8off.samples.databases.redis.repository.entity.Settings;

import java.time.Duration;
import java.time.Instant;


@Service
public class SettingsService {
    private static final String entityPrefix = "settings";
    private final KeyValuesRepository<Settings> settingsRepository;

    public SettingsService(
            @Value("${spring.application.name}") String applicationPrefix,
            RedisConnectionFactory connectionFactory
    ) {
        this.settingsRepository = new KeyValuesRepository<>(applicationPrefix, entityPrefix, connectionFactory);
    }

    public Settings get(String id) {
        return settingsRepository.get(id);
    }

    public void save(Settings settings) {
        settings.setUpdatedAt(Instant.now());
        save(settings, null);
    }

    public void save(Settings settings, Integer ttl) {
        settingsRepository.put(settings.getId(), settings, ttl);
    }

    public void delete(String id) {
        settingsRepository.delete(id);
    }

    public Duration getExpire(String id) {
        return settingsRepository.getExpire(id);
    }

}
