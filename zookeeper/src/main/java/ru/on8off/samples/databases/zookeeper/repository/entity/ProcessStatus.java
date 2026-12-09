package ru.on8off.samples.databases.zookeeper.repository.entity;

import java.time.Instant;

public record ProcessStatus (String nodeId, Status status, Instant timestamp){

    public enum Status {
        IN_PROGRESS,
        DONE
    }

    public String serialize() {
        return "%s;%s;%s".formatted(nodeId, status, timestamp);
    }

    public static ProcessStatus deserialize(String str) {
        if (str == null) {
            return null;
        }
        String[] parts = str.split(";", 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid serialized ProcessStatus: " + str);
        }
        return new ProcessStatus(
                parts[0],
                Status.valueOf(parts[1]),
                Instant.parse(parts[2])
        );
    }
}
