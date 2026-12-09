package ru.on8off.samples.databases.zookeeper.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ProcessRepositoryTest {
    @Autowired
    ProcessRepository processRepository;

    @Test
    void testProcesses() {
        var tasks = List.of(
                "test-process-"+ UUID.randomUUID(),
                "test-process-"+ UUID.randomUUID(),
                "test-process-"+ UUID.randomUUID(),
                "test-process-"+ UUID.randomUUID(),
                "test-process-"+ UUID.randomUUID()
        );
        Supplier<List<String>> processor = () -> {
            List<String> dones = new ArrayList<>();
            for (String task : tasks) {
                try {
                    if(processRepository.tryStartProcess(task)){
                        Thread.sleep(ThreadLocalRandom.current().nextInt(100, 150));
                        processRepository.setDone(task);
                        dones.add(task);
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            return dones;
        };

        List<List<String>> results;
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = IntStream.range(0, 2).mapToObj(i -> CompletableFuture.supplyAsync(processor, executor)).toList();
            results = futures.stream().map(CompletableFuture::join).toList();
        }

        assertEquals(2, results.size());
        assertEquals(5, results.get(0).size() + results.get(1).size());

        Set<String> set = new HashSet<>(results.get(0));
        set.addAll(results.get(1));
        assertEquals(5, set.size());

    }
}