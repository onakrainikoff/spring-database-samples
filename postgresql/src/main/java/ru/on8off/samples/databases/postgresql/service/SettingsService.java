package ru.on8off.samples.databases.postgresql.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.postgresql.repository.SettingsRepository;
import ru.on8off.samples.databases.postgresql.repository.entity.Settings;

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
    public Settings create(Settings creating) {
        if (creating.getId() != null) {
            throw new IllegalArgumentException("Entity 'id' must be null for create, but actually id=%s".formatted(creating.getId()));
        }
        return settingsRepository.create(creating);
    }

    @Transactional
    public Settings update(Settings updating) {
        if (settingsRepository.getForUpdate(updating.getId()) == null) {
            throw new IllegalArgumentException("Entity with id=%s not exists".formatted(updating.getId()));
        }
        return settingsRepository.update(updating);
    }

    @Transactional
    public Settings getAndUpdate(Long id, Function<Settings, Settings> updatedSupplier) {
        Settings current = settingsRepository.getForUpdate(id);
        if (current == null) {
            throw new IllegalArgumentException("Entity with id=%s not exists".formatted(id));
        }
        Settings updated = updatedSupplier.apply(current);
        return settingsRepository.update(updated);
    }

    @Transactional
    public void delete(Long id) {
        settingsRepository.delete(id);
    }

}
