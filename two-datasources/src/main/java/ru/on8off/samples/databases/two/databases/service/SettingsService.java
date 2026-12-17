package ru.on8off.samples.databases.two.databases.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.two.databases.repository.mysql.SettingsRepository;
import ru.on8off.samples.databases.two.databases.repository.mysql.entity.Settings;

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
    public Settings create(Settings creating) {
        if (creating.getId() != null) {
            throw new IllegalArgumentException("Entity 'id' must be null for create, but actually id=%s".formatted(creating.getId()));
        }
        if (creating.getVersion() != null) {
            throw new IllegalArgumentException("Entity 'version' must be null for create, but actually version=%s".formatted(creating.getVersion()));
        }
        return settingsRepository.save(creating);
    }

    @Transactional(transactionManager = "mysqlTransactionManager")
    public Settings update(Settings updating) {
        if (updating.getId() == null) {
            throw new IllegalArgumentException("Entity 'id' must not be null for update");
        }
        if (updating.getVersion() == null) {
            throw new IllegalArgumentException("Entity 'version' must not be null for update");
        }
        Settings current = settingsRepository.findById(updating.getId())
                .orElseThrow(() -> new IllegalArgumentException("Entity with id=%s not exists".formatted(updating.getId())));
        updating.setCreatedAt(current.getCreatedAt());
        return settingsRepository.save(updating);
    }

    @Transactional(transactionManager = "mysqlTransactionManager")
    public void delete(Long id){
        settingsRepository.deleteById(id);
    }
}
