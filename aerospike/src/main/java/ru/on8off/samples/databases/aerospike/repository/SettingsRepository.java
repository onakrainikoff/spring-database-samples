package ru.on8off.samples.databases.aerospike.repository;


import org.springframework.data.aerospike.repository.AerospikeRepository;
import ru.on8off.samples.databases.aerospike.repository.entity.Settings;

public interface SettingsRepository extends AerospikeRepository<Settings, String> {}
