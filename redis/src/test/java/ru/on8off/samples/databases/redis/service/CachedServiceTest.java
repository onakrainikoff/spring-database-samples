package ru.on8off.samples.databases.redis.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import ru.on8off.samples.databases.redis.TestcontainersConfiguration;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CachedServiceTest {
    @Autowired
    CachedService cachedService;

    @Test
    void getById() {
        var id = "test-cache-"+ UUID.randomUUID();
        var counter = new AtomicLong();
        var result = cachedService.getById(id, (_) ->{
            counter.incrementAndGet();
            return null;
        });
        assertNull(result);
        assertEquals(1, counter.get());

        result = cachedService.getById(id, (_) ->{
            counter.incrementAndGet();
            return "1";
        });
        assertNull(result);
        assertEquals(1, counter.get());

        id = "test-cache-"+ UUID.randomUUID();
        result = cachedService.getById(id, (_) ->{
            counter.incrementAndGet();
            return "2";
        });
        assertEquals("2", result);
        assertEquals(2, counter.get());
    }

    @Test
    void getById2() {
        var id2 = "test-cache-"+ UUID.randomUUID();
        var counter2 = new AtomicLong();
        var result2 = cachedService.getById2(id2, (_)-> {
            counter2.incrementAndGet();
            return Map.of("p1", "1");
        });
        assertEquals(1, counter2.get());
        assertEquals(Map.of("p1", "1"), result2);


        result2 = cachedService.getById2(id2, (_)-> {
            counter2.incrementAndGet();
            return Map.of("p1", "2");
        });
        assertEquals(1, counter2.get());
        assertEquals(Map.of("p1", "1"), result2);

    }
}