package ru.on8off.samples.databases.aerospike.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.on8off.samples.databases.aerospike.repository.SettingsRepository;
import ru.on8off.samples.databases.aerospike.repository.entity.Settings;

import java.time.Instant;


@Service
public class SettingsService {
    @Autowired
    private SettingsRepository settingsRepository;


    public Settings get(String id) {
        return settingsRepository.findById(id).orElse(null);
    }

    public Settings save(Settings settings) {
        if(settings.getCreatedAt() == null) {
            settings.setCreatedAt(Instant.now());
        }
        settings.setUpdatedAt(Instant.now());
        return settingsRepository.save(settings);
    }

    public void delete(String id) {
        settingsRepository.deleteById(id);
    }

}
