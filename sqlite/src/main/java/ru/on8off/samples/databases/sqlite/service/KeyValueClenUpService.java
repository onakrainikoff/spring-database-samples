package ru.on8off.samples.databases.sqlite.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(value = "scheduled.keyvalue.cleanup.enabled", havingValue = "true")
public class KeyValueClenUpService {
    @Autowired
    private KeyValueService keyValueService;
    @Value("${scheduled.keyvalue.cleanup.batch-size:500}")
    private int batchSize;
    @Value("${scheduled.keyvalue.cleanup.vacuum-pages:200}")
    private int vacuumPages;
    @Autowired
    private JdbcTemplate jdbcTemplate;


    @Scheduled(cron = "${scheduled.keyvalue.cleanup.cron}")
    public void cleanup() {
        log.info("Expired KeyValue cleanup is started");
        int count = 0;
        int deleted;
        do {
            deleted = keyValueService.deleteExpired(batchSize);
            count += deleted;
        } while (deleted == batchSize);
        log.info("Deleted {} expired KeyValue, call incrementalVacuum", count);
        jdbcTemplate.execute("PRAGMA incremental_vacuum(" + vacuumPages + ")");
        log.info("Expired KeyValue cleanup done");
    }

}
