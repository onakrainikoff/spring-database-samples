package ru.on8off.samples.databases.cassandra.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.cassandra.repository.cql.SettingsRepository;
import ru.on8off.samples.databases.cassandra.repository.cql.entity.Settings;

import java.util.UUID;

@Service
public class SettingsService {
    @Autowired
    private SettingsRepository settingsRepository;


    public Settings getById(UUID id){
        return settingsRepository.get(id);
    }

    public Settings create(Settings newSettings) {
        Settings settings = settingsRepository.create(newSettings);
        if (settings == null) {
            throw new IllegalArgumentException("Settings with id=%s already exists".formatted(newSettings.getId()));
        }
        return settings;
    }

    public Settings update(Settings updatedSettings) {
        Settings settings = settingsRepository.update(updatedSettings);
        if (settings == null) {
            throw new IllegalArgumentException("Settings with id=%s not exists".formatted(updatedSettings.getId()));
        }
        return settings;
    }

    public void delete(UUID id) {
        settingsRepository.delete(id);
    }
}
