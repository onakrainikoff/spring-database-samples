package ru.on8off.samples.databases.cassandra.repository.jpa.entity;

import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.domain.PageRequest;

import java.nio.ByteBuffer;
import java.util.Base64;

public record PagedRequest (
        int pageSize,
        String nextPageState
) {

    public PagedRequest {
        if (pageSize <= 0 || pageSize > 5000) {
            throw new IllegalArgumentException("pageSize must be between 1 and 5000");
        }
    }

    public PagedRequest(int pageSize) {
        if (pageSize <= 0 || pageSize > 5000) {
            throw new IllegalArgumentException("pageSize must be between 1 and 5000");
        }
        this(pageSize, null);
    }

    public CassandraPageRequest request() {
        return  nextPageState == null
                ? CassandraPageRequest.first(pageSize)
                : CassandraPageRequest.of(PageRequest.of(0, pageSize), decodePagingState(nextPageState));
    }

    public static ByteBuffer decodePagingState(String state) {
        return ByteBuffer.wrap(Base64.getUrlDecoder().decode(state));
    }
}
