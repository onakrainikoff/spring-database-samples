package ru.on8off.samples.databases.zookeeper.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "zookeeper")
public record ZooKeeperProperties(
        String connectString,
        String namespace,
        Integer sessionTimeoutMs,
        Integer connectionTimeoutMs,
        RetryProperties retry
) {
    public ZooKeeperProperties {
        if (connectString == null || connectString.isBlank()) {
            throw new IllegalArgumentException("Param 'zookeeper.connect-string' must not be blank");
        }
        if (namespace != null) {
            namespace = namespace.replaceAll("^/+", "");
            if (namespace.isBlank()) {
                namespace = null;
            }
        }
        if (sessionTimeoutMs == null) {
            sessionTimeoutMs = 30000;
        }
        if (connectionTimeoutMs == null) {
            connectionTimeoutMs = 10000;
        }
        if (retry == null) {
            retry = new RetryProperties(null, null);
        }
    }

    public record RetryProperties(
            Integer baseSleepMs,
            Integer maxRetries
    ) {
        public RetryProperties {
            if (baseSleepMs == null) {
                baseSleepMs = 1000;
            }
            if (maxRetries == null) {
                maxRetries = 3;
            }
        }
    }
}
