package ru.on8off.samples.databases.memcached.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.on8off.samples.databases.memcached.TestcontainersConfiguration;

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
    void testDtoCaching() {
        var id = "test-cache-"+ UUID.randomUUID();
        var counter = new AtomicLong();

        var result = cachedService.getDtoById(id, (_) ->{
            counter.incrementAndGet();
            return null;
        });
        assertNull(result);
        assertEquals(1, counter.get());

        result = cachedService.getDtoById(id, (_) ->{
            counter.incrementAndGet();
            return new CachedService.DTO(Map.of("p1", "1"));
        });
        assertNull(result);
        assertEquals(1, counter.get());

        var newId = "test-cache-"+ UUID.randomUUID();
        result = cachedService.getDtoById(newId, (_) ->{
            counter.incrementAndGet();
            return new CachedService.DTO(Map.of());
        });
        assertNotNull(result);
        assertEquals(0, result.properties().size());
        assertEquals(2, counter.get());
    }


    @Test
    void testJavaTypeCaching() {
        var id = "test-cache-"+ UUID.randomUUID();
        var counter = new AtomicLong();

        var result = cachedService.getJavaTypeById(id, (_) ->{
            counter.incrementAndGet();
            return null;
        });
        assertNull(result);
        assertEquals(1, counter.get());

        result = cachedService.getJavaTypeById(id, (_) ->{
            counter.incrementAndGet();
            return Map.of("p1", "1");
        });
        assertNull(result);
        assertEquals(1, counter.get());

        var newId = "test-cache-"+ UUID.randomUUID();
        result = cachedService.getJavaTypeById(newId, (_) ->{
            counter.incrementAndGet();
            return Map.of();
        });
        assertNotNull(result);
        assertEquals(0, result.size());
        assertEquals(2, counter.get());

    }
}