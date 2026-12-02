package ru.on8off.samples.databases.sqlite.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.sqlite.repository.KeyValueRepository;
import ru.on8off.samples.databases.sqlite.repository.entity.KeyValue;
import ru.on8off.samples.databases.sqlite.repository.entity.LocalDateTimeConverter;
import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class KeyValueService {
    @Autowired
    private KeyValueRepository keyValueRepository;
    @Autowired
    private LocalDateTimeConverter localDateTimeConverter;

    public KeyValue get(String key) {
        return keyValueRepository.findById(key)
                .filter(kv ->
                    kv.getExpiresAt() == null || kv.getExpiresAt().isAfter(LocalDateTime.now())
                )
                .orElse(null);
    }

    @Transactional
    public KeyValue put(String key, JsonNode value, Integer ttlSec) {
        LocalDateTime expiresAt;
        if (ttlSec != null && ttlSec > 0) {
            expiresAt = localDateTimeConverter.truncate(LocalDateTime.now().plusSeconds(ttlSec));
        } else {
            expiresAt = null;
        }

        KeyValue keyValue = keyValueRepository.findById(key)
                .map(kv-> {
                    kv.setValue(value);
                    kv.setExpiresAt(expiresAt);
                    return kv;
                })
                .orElse(new KeyValue(key, value, expiresAt));
        return keyValueRepository.save(keyValue);
    }

    @Transactional
    public void delete(String key) {
        keyValueRepository.deleteById(key);
    }

    @Transactional
    public int deleteExpired(int batchSize) {
        long now = localDateTimeConverter.convertToDatabaseColumn(LocalDateTime.now());
        return keyValueRepository.deleteExpiredBatch(now, batchSize);
    }

}
