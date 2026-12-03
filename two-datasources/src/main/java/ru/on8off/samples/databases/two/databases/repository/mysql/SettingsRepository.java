package ru.on8off.samples.databases.two.databases.repository.mysql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.two.databases.repository.mysql.entity.Settings;

import java.util.List;

@Repository
public interface SettingsRepository extends JpaRepository<Settings, Long>, JpaSpecificationExecutor<Settings> {}
