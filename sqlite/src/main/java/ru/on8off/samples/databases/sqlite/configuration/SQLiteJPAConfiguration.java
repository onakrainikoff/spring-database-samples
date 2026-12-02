package ru.on8off.samples.databases.sqlite.configuration;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.Session;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import ru.on8off.samples.databases.sqlite.repository.entity.LocalDateTimeConverter;

import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;

@Configuration
public class SQLiteJPAConfiguration {

    /**
     * Override standard TransactionManager for read/write performance optimization:
     * - @Transactional(readOnly = false) will be as BEGIN IMMEDIATE for correct blocking writing without deadlocks;
     * - @Transactional(readOnly = true) will be as DEFERRED for non-blocking parallel reading;
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf) {
            @Override
            protected void doBegin(Object transaction, TransactionDefinition definition) {
                super.doBegin(transaction, definition);
                // for @Transactional(readOnly = false)
                if (!definition.isReadOnly()) {
                    EntityManagerHolder emHolder = (EntityManagerHolder) TransactionSynchronizationManager.getResource(obtainEntityManagerFactory());
                    if (emHolder != null) {
                        emHolder.getEntityManager().unwrap(Session.class).doWork(conn -> {
                            try (Statement stmt = conn.createStatement()) {
                                // Change DEFERRED to IMMEDIATE
                                stmt.execute("ROLLBACK");
                                stmt.execute("BEGIN IMMEDIATE");
                            }
                        });
                    }
                }
            }
        };
    }

    @Bean
    public DateTimeProvider millisDateTimeProvider(LocalDateTimeConverter localDateTimeConverter) {
        return () -> Optional.of(localDateTimeConverter.truncate(LocalDateTime.now()));
    }

}
