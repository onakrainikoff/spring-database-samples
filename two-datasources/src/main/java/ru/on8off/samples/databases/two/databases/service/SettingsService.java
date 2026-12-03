package ru.on8off.samples.databases.two.databases.service;


import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.two.databases.repository.mysql.SettingsRepository;
import ru.on8off.samples.databases.two.databases.repository.mysql.entity.Settings;

import java.util.Objects;

@Service
@Transactional(readOnly = true, transactionManager = "mysqlTransactionManager")
public class SettingsService {
    @Autowired
    private SettingsRepository settingsRepository;


    public Page<Settings> find(Specification<Settings> filter, Pageable pageable) {
        return settingsRepository.findAll(filter, pageable);
    }

    public Settings getById(Long id){
        return settingsRepository.findById(id).orElse(null);
    }

    @Transactional(transactionManager = "mysqlTransactionManager")
    public Settings create(Settings settings) {
        return settingsRepository.save(settings);
    }

    @Transactional(transactionManager = "mysqlTransactionManager")
    public Settings update(Settings updatedSettings) {
        Settings currentElement = settingsRepository.findById(updatedSettings.getId())
                .orElseThrow(() -> new EntityNotFoundException("Settings not found: id=" + updatedSettings.getId()));
        if(!Objects.equals(currentElement.getVersion(), updatedSettings.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(Settings.class, updatedSettings.getId());
        }
        return settingsRepository.saveAndFlush(updatedSettings);
    }

    @Transactional(transactionManager = "mysqlTransactionManager")
    public void delete(Long id){
        settingsRepository.deleteById(id);
    }
}
