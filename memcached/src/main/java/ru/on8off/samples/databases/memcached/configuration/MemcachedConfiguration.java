package ru.on8off.samples.databases.memcached.configuration;

import net.rubyeye.xmemcached.MemcachedClient;
import net.rubyeye.xmemcached.MemcachedClientBuilder;
import net.rubyeye.xmemcached.XMemcachedClientBuilder;
import net.rubyeye.xmemcached.command.BinaryCommandFactory;
import net.rubyeye.xmemcached.impl.KetamaMemcachedSessionLocator;
import net.rubyeye.xmemcached.utils.AddrUtil;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
@EnableConfigurationProperties(MemcachedProperties.class)
public class MemcachedConfiguration {

    @Bean(destroyMethod = "shutdown")
    public MemcachedClient memcachedClient(MemcachedProperties properties) throws IOException {
        MemcachedClientBuilder builder = new XMemcachedClientBuilder(AddrUtil.getAddresses(properties.servers()));
        builder.setConnectionPoolSize(properties.poolSize());
        builder.setConnectTimeout(properties.connectTimeout().toMillis());
        builder.setOpTimeout(properties.opTimeout().toMillis());
        builder.setCommandFactory(new BinaryCommandFactory());
        builder.setSessionLocator(new KetamaMemcachedSessionLocator());
        return builder.build();
    }

}
