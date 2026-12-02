package ru.on8off.samples.databases.sqlite.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.sqlite.repository.CounterRepository;
import ru.on8off.samples.databases.sqlite.repository.entity.Counter;
import ru.on8off.samples.databases.sqlite.repository.entity.LocalDateTimeConverter;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class CounterService {
    @Autowired
    private CounterRepository counterRepository;
    @Autowired
    private LocalDateTimeConverter localDateTimeConverter;

    public Long get(String key) {
        return counterRepository.findById(key).map(Counter::getValue).orElse(0L);
    }

    @Transactional
    public Long incrementAndGet(String key, long delta) {
        return counterRepository.incrementAndGet(
                key,
                delta,
                localDateTimeConverter.convertToDatabaseColumn(LocalDateTime.now())
        ).getValue();
    }

    public Counter getCounter(String key) {
        return counterRepository.findById(key).orElse(null);
    }

    @Transactional
    public Counter incrementAndGetCounter(String key, long delta) {
        return counterRepository.incrementAndGet(
                key,
                delta,
                localDateTimeConverter.convertToDatabaseColumn(LocalDateTime.now())
        );
    }

    @Transactional
    public void delete(String key) {
        counterRepository.deleteById(key);
    }


}
