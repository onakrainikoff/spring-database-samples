package ru.on8off.samples.databases.postgresql.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.postgresql.repository.jdbc.SettingsRepository;
import ru.on8off.samples.databases.postgresql.repository.jdbc.entity.Settings;

import java.util.function.Function;

@Service
public class SettingsService {
    @Autowired
    private SettingsRepository settingsRepository;

    @Transactional(readOnly = true)
    public Settings getById(Long id){
        return settingsRepository.get(id);
    }

    @Transactional
    public Settings create(Settings newSettings) {
        return settingsRepository.create(newSettings);
    }

    @Transactional
    public Settings update(Settings updatedSettings) {
        if (settingsRepository.getForUpdate(updatedSettings.getId()) == null) {
            throw new IllegalArgumentException("Settings not found: id=" + updatedSettings.getId());
        }
        return settingsRepository.update(updatedSettings);
    }

    @Transactional
    public Settings getAndUpdate(Long id, Function<Settings, Settings> updatedSupplier) {
        Settings current = settingsRepository.getForUpdate(id);
        if (current == null) {
            throw new IllegalArgumentException("Settings not found: id=" + id);
        }
        Settings updated = updatedSupplier.apply(current);
        return settingsRepository.update(updated);
    }

    @Transactional
    public void delete(Long id) {
        settingsRepository.delete(id);
    }

}
