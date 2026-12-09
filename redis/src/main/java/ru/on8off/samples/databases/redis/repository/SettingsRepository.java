package ru.on8off.samples.databases.redis.repository;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.redis.repository.entity.Settings;

@Repository
public interface SettingsRepository extends ListCrudRepository<Settings, String> {}
