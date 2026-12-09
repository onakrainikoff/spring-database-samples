package ru.on8off.samples.databases.zookeeper.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.zookeeper.metadata.ZookeeperMetadataStore;
import org.springframework.stereotype.Repository;
import ru.on8off.samples.databases.zookeeper.repository.entity.ProcessStatus;

import java.time.Duration;
import java.time.Instant;

@Repository
public class ProcessRepository {
    private final String nodeId;
    private final LocksRepository locksRepository;
    private final ZookeeperMetadataStore metadataStore;

    public ProcessRepository(
            @Value("${spring.application.node-id}") String nodeId,
            LocksRepository locksRepository,
            ZookeeperMetadataStore metadataStore
    ) {
        this.nodeId = nodeId;
        this.locksRepository = locksRepository;
        this.metadataStore = metadataStore;
    }

    public ProcessStatus getStatus(String id) {
        return ProcessStatus.deserialize(metadataStore.get(id));
    }

    public boolean tryStartProcess(String id) {
        return locksRepository.supplyWithLock(id, 500, ()-> {

            ProcessStatus currentStatus = getStatus(id);
            if (currentStatus != null && (currentStatus.status() == ProcessStatus.Status.DONE)) {
                return false;
            }
            if(currentStatus != null && currentStatus.status() == ProcessStatus.Status.IN_PROGRESS && Duration.between(currentStatus.timestamp(), Instant.now()).toMinutes() < 15) {
                return false;
            }
            metadataStore.put(id, new ProcessStatus(nodeId, ProcessStatus.Status.IN_PROGRESS, Instant.now()).serialize());
            return true;

        }).orElse(false);
    }

    public boolean setDone(String id) {
        return locksRepository.supplyWithLock(id, 500, ()-> {
                metadataStore.put(id, new ProcessStatus(nodeId, ProcessStatus.Status.DONE, Instant.now()).serialize());
                return true;
        }).orElse(false);
    }


}
