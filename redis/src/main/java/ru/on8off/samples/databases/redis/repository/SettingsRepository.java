package ru.on8off.samples.databases.redis.repository;

import org.springframework.data.repository.ListCrudRepository;
import ru.on8off.samples.databases.redis.repository.entity.Settings;


public interface SettingsRepository extends ListCrudRepository<Settings, String> {}
