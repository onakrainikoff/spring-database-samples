package ru.on8off.samples.databases.redis.repository;

import io.github.bucket4j.*;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.redisson.Bucket4jRedisson;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.command.CommandAsyncExecutor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Keys pattern: {applicationPrefix}:rate-limiters:{id}
 * Examples:
 *  example-application:rate-Limiters:api-rps-id123456789
 *
 */
@Repository
public class RateLimitersRepository {
    private  final ProxyManager<String> proxyManager;
    private static final String repositoryPrefix = "rate-limiters";
    private final String keyPrefix;

    public RateLimitersRepository(
            @Value("${spring.application.name}") String applicationPrefix,
            RedissonClient redissonClient

    ) {
        Duration ttl = Duration.ofMinutes(10);
        CommandAsyncExecutor commandExecutor = ((Redisson) redissonClient).getCommandExecutor();
        this.proxyManager =  Bucket4jRedisson.casBasedBuilder(commandExecutor)
                    .expirationAfterWrite(ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(ttl))
                    .build();
        this.keyPrefix = "%s:%s:".formatted(applicationPrefix, repositoryPrefix) + "%s";
    }


    public Bucket getGreedyRateLimiter(String id, int rps, int burst) {
        return getRateLimiter(id, Bandwidth.builder()
                .capacity(burst)
                .refillGreedy(rps,Duration.ofSeconds(1))
                .build()
        );
    }

    public Bucket getThrottlingRateLimiter(String id, int intervalMs) {
        return getRateLimiter(id, Bandwidth.builder()
                .capacity(1)
                .refillIntervally(1, Duration.ofMillis(intervalMs))
                .build()
        );
    }

    public Bucket getRateLimiter(String id, Bandwidth limit) {
        return getRateLimiter(id, List.of(limit));
    }

    public Bucket getRateLimiter(String id, List<Bandwidth> limits) {
        String key = getKeyFor(id);
        ConfigurationBuilder configurationBuilder = BucketConfiguration.builder();
        for (Bandwidth limit : limits) {
            configurationBuilder.addLimit(limit);
        }
        final BucketConfiguration bucketConfiguration =  configurationBuilder.build();
        return proxyManager.builder().build(key, () -> bucketConfiguration);
    }

    public long doWithRateLimiter(Bucket limiter, Runnable runnable) {
        ConsumptionProbe probe = limiter.tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            runnable.run();
            return 0;
        } else  {
            return  TimeUnit.NANOSECONDS.toMillis(probe.getNanosToWaitForRefill());
        }
    }


    private String getKeyFor(String id) {
        Objects.requireNonNull(id, "Param 'id' must not be null");
        return keyPrefix.formatted(id);
    }


}
