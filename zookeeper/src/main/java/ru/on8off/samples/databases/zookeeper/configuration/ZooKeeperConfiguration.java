package ru.on8off.samples.databases.zookeeper.configuration;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.leader.DefaultCandidate;
import org.springframework.integration.zookeeper.config.LeaderInitiatorFactoryBean;
import org.springframework.integration.zookeeper.metadata.ZookeeperMetadataStore;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableConfigurationProperties(ZooKeeperProperties.class)
@EnableScheduling
public class ZooKeeperConfiguration {

    @Bean(initMethod = "start", destroyMethod = "close")
    public CuratorFramework curatorFramework(ZooKeeperProperties zooKeeperProperties) {
        ExponentialBackoffRetry retryPolicy = new ExponentialBackoffRetry(
                zooKeeperProperties.retry().baseSleepMs(),
                zooKeeperProperties.retry().maxRetries()
        );
        CuratorFrameworkFactory.Builder builder = CuratorFrameworkFactory.builder()
                .connectString(zooKeeperProperties.connectString())
                .sessionTimeoutMs(zooKeeperProperties.sessionTimeoutMs())
                .connectionTimeoutMs(zooKeeperProperties.connectionTimeoutMs())
                .retryPolicy(retryPolicy);
        if (zooKeeperProperties.namespace() != null) {
            builder.namespace(zooKeeperProperties.namespace());
        }
        return builder.build();
    }

    @Bean
    public LeaderInitiatorFactoryBean leaderInitiator(
            @Value("${spring.application.node-id}") String nodeId,
            @Value("${spring.application.leader-election.role}") String role,
            @Value("${spring.application.leader-election.path}") String path,
            CuratorFramework client
    ) {
        LeaderInitiatorFactoryBean factoryBean = new LeaderInitiatorFactoryBean();
        factoryBean.setClient(client);
        factoryBean.setPath(path);
        factoryBean.setCandidate(new DefaultCandidate(nodeId, role));
        return factoryBean;
    }

    @Bean
    public ZookeeperMetadataStore zookeeperMetadataStore(CuratorFramework client) {
        ZookeeperMetadataStore store = new ZookeeperMetadataStore(client);
        store.setRoot("/processing");
        return store;
    }
}
