package ru.on8off.samples.databases.cassandra.repository.jpa.entity;

import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.domain.Slice;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.List;

public record PagedResult<T>(
        List<T> items,
        String nextPageState,
        boolean hasNext
) {

    public static <T> PagedResult<T> of(Slice<T> slice) {
        String nextPageState = null;
        if (slice.hasNext() && slice.getPageable() instanceof CassandraPageRequest nextReq) {
            nextPageState = encodePagingState(nextReq.getPagingState());
        }
        return new PagedResult<>(slice.getContent(), nextPageState, slice.hasNext());
    }

    public PagedRequest next(int pageSize) {
        if (hasNext) {
            return new PagedRequest(pageSize, nextPageState);
        }
        return null;
    }

    public static String encodePagingState(ByteBuffer buffer) {
        if (buffer == null) {
            return null;
        }
        byte[] bytes = new byte[buffer.remaining()];
        buffer.duplicate().get(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
