package ru.on8off.samples.databases.postgresql.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.on8off.samples.databases.postgresql.repository.jdbc.CounterRepository;
import ru.on8off.samples.databases.postgresql.repository.jdbc.entity.Counter;

import java.util.function.Function;

@Service
public class CounterService {
    @Autowired
    private CounterRepository counterRepository;

    @Transactional
    public Counter create(Counter newCounter) {
        return counterRepository.create(newCounter.getName(), newCounter.getValue());
    }
    @Transactional(readOnly = true)
    public Counter getById(Integer id) {
        return counterRepository.get(id);
    }


    @Transactional
    public Counter update(Counter updatedCounter) {
        if (counterRepository.getForUpdate(updatedCounter.getId()) == null) {
            throw new RuntimeException("Counter not foud: id=" + updatedCounter.getId());
        }
        return counterRepository.update(updatedCounter.getId(), updatedCounter.getName(), updatedCounter.getValue());
    }

    @Transactional
    public Counter getAndUpdate(Integer id, Function<Counter,Counter> updatedSupplier) {
        Counter current = counterRepository.getForUpdate(id);
        if (current == null) {
            throw new RuntimeException("Counter not foud: id=" + id);
        }
        Counter updated = updatedSupplier.apply(current);
        return counterRepository.update(updated.getId(), updated.getName(), updated.getValue());
    }

    @Transactional
    public Long increment(Integer id, long delta) {
        Long value = counterRepository.increment(id, delta);
        if (value == null) {
            throw new RuntimeException("Counter not foud: id=" + id);
        }
        return value;
    }

    @Transactional
    public boolean delete(Integer id) {
        return counterRepository.delete(id);
    }

}
