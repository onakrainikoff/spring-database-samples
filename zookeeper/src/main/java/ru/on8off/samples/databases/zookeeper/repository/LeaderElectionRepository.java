package ru.on8off.samples.databases.zookeeper.repository;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.curator.framework.CuratorFramework;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.integration.leader.Context;
import org.springframework.integration.leader.event.OnGrantedEvent;
import org.springframework.integration.leader.event.OnRevokedEvent;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Repository
@Slf4j
public class LeaderElectionRepository {
    @Getter
    @Value("${spring.application.node-id}")
    private String nodeId;

    @Getter
    @Value("${spring.application.leader-election.role}")
    private String role;

    @Getter
    @Value("${spring.application.leader-election.path}")
    private String path;
    @Autowired
    private CuratorFramework client;
    private final AtomicBoolean isLeader = new AtomicBoolean(false);
    private volatile Context leaderContext;

    @EventListener
    public void onLeadershipGranted(OnGrantedEvent event) {
        this.leaderContext = event.getContext();
        this.isLeader.set(true);
        log.info("Leadership granted for nodeId={}", nodeId);
    }

    @EventListener
    public void onLeadershipRevoked(OnRevokedEvent event) {
        this.isLeader.set(false);
        this.leaderContext = null;
        log.info("Leadership revoked for nodeId={}", nodeId);
    }

    public void revokeLeadership() {
        if (leaderContext != null && isLeader.get()) {
            leaderContext.yield();
            isLeader.set(false);
            log.info("Leadership manually revoked for nodeId={}", nodeId);
        }
    }

    public boolean isCurrentNodeLeader(){
        return isLeader.get();
    }

    public Optional<String> getLeaderNodeId() {
        String rolePath = path + "/" + role;
        try {
            if (client.checkExists().forPath(rolePath) == null) {
                return Optional.empty();
            }
            List<String> children = client.getChildren().forPath(rolePath);
            if (children.isEmpty()) {
                return Optional.empty();
            }
            String leaderNodeName = children.stream()
                    .min(Comparator.comparing(this::extractSequenceNumber))
                    .orElseThrow();
            byte[] data = client.getData().forPath(rolePath + "/" + leaderNodeName);
            return Optional.of(new String(data, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private String extractSequenceNumber(String nodeName) {
        int lastDashIndex = nodeName.lastIndexOf('-');
        return (lastDashIndex != -1) ? nodeName.substring(lastDashIndex + 1) : nodeName;
    }

}
