package ru.on8off.samples.databases.zookeeper.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LeaderElectionRepositoryTest {
    @Autowired
    LeaderElectionRepository leaderElectionRepository;

    @Test
    void testLeaderElection() throws InterruptedException {
        assertTrue(leaderElectionRepository.isCurrentNodeLeader());
        assertEquals(leaderElectionRepository.getNodeId(), leaderElectionRepository.getLeaderNodeId().get());
        leaderElectionRepository.revokeLeadership();
        Thread.sleep(100);
        assertTrue(leaderElectionRepository.isCurrentNodeLeader());
        assertEquals(leaderElectionRepository.getNodeId(), leaderElectionRepository.getLeaderNodeId().get());
    }
}