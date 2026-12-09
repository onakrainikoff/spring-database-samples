package ru.on8off.samples.databases.aerospike.repository;

import com.aerospike.client.*;
import com.aerospike.client.Record;
import com.aerospike.client.policy.Policy;
import com.aerospike.client.policy.WritePolicy;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Objects;

/**
 * Set name pattern: {applicationPrefix}__counters
 * Examples:
 *  example-application__counters
 */
@Repository
@Getter
public class CountersRepository {
    private final String namespace;
    private final String setName;
    private final IAerospikeClient aerospikeClient;
    private static final String COUNT_BIN = "cnt";
    private final Policy countersReadPolicy;
    private final WritePolicy countersWritePolicy;

    public CountersRepository(
            @Value("${spring.data.aerospike.namespace}") String namespace,
            @Value("${spring.application.name}") String applicationSetPrefix,
            IAerospikeClient aerospikeClient
    ) {
        this.namespace = namespace;
        this.setName = "%s__%s:".formatted(applicationSetPrefix, "counters");
        this.aerospikeClient = aerospikeClient;

        this.countersReadPolicy = new Policy(aerospikeClient.getReadPolicyDefault());
        countersReadPolicy.totalTimeout = 100;

        this.countersWritePolicy = new WritePolicy(aerospikeClient.getWritePolicyDefault());
        countersWritePolicy.totalTimeout = 500;
    }

    public Long get(String id){
        Key key = getKeyFor(id);
        Record record = aerospikeClient.get(countersReadPolicy, key, COUNT_BIN);
        return record != null ? record.getLong(COUNT_BIN) : 0L;
    }

    /**
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public Long increment(String id, int ttlSec) {
        return addAndGet(id, 1L, ttlSec);
    }

    /**
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public long decrement(String id, int ttlSec) {
        return addAndGet(id, -1L, ttlSec);
    }

    /**
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public Long addAndGet(String id, long delta, int ttlSec) {
        Key key = getKeyFor(id);
        WritePolicy wp = new WritePolicy(countersWritePolicy);
        wp.expiration = ttlSec;
        Record record = aerospikeClient.operate(wp, key,
                Operation.add(new Bin(COUNT_BIN, delta)),
                Operation.get(COUNT_BIN)
        );

        return record.getLong(COUNT_BIN);
    }

    /**
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public void set(String id, long value, Integer ttlSec) {
        Key key = getKeyFor(id);
        WritePolicy wp = new WritePolicy(countersWritePolicy);
        wp.expiration = ttlSec;
        aerospikeClient.put(wp, key, new Bin(COUNT_BIN, value));
    }

    /**
     * @param ttlSec: 0 = namespace default, -1 = infinity, -2 = do not change current ttl
     */
    public void reset(String id, Integer ttlSec){
        set(id, 0L, ttlSec);
    }

    public void delete(String id){
        Key key = getKeyFor(id);
        aerospikeClient.delete(countersWritePolicy, key);
    }

    public Duration getExpire(String id){
        Key key = getKeyFor(id);
        Record record = aerospikeClient.getHeader(countersReadPolicy, key);
        if (record == null || record.getTimeToLive() <= 0) {
            return null;
        }
        return Duration.ofSeconds(record.getTimeToLive());
    }

    public boolean isExists(String id) {
        Key key = getKeyFor(id);
        return aerospikeClient.exists(countersReadPolicy, key);
    }

    private Key getKeyFor(String id) {
        Objects.requireNonNull(id, "Param 'id' must not be null");
        return new Key(namespace, setName, id);
    }

    private Duration getTtl(Integer ttlSec) {
        if (ttlSec == null || ttlSec < 1 ) {
            return null;
        } else {
            return Duration.ofSeconds(ttlSec);
        }
    }

}
