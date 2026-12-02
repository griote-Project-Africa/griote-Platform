package com.grioteproject.platform.support;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base class for every {@code *IT}: real PostgreSQL, real migrations, exactly as in production.
 *
 * The container is started once per JVM, in a static block, and never stopped by JUnit: one
 * database for the whole suite, not one per class. It must not be a JUnit {@code @Container}
 * either: that stops it after each class, while Spring keeps the cached application context
 * pointing at the stopped one, and the next class fails on "connection refused". Ryuk removes
 * the container when the JVM exits. The price is that state outlives a class, so <b>isolation
 * is the subclass's job</b>:
 * <ul>
 *   <li>annotate the test class {@code @Transactional}: Spring rolls back after each test;</li>
 *   <li>when a rollback cannot work (code that commits), call {@link #resetSchema()}.</li>
 * </ul>
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class PostgresIT {

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @Autowired
    private Flyway flyway;

    /** Drops everything and replays the migrations from V1. Seconds, not milliseconds. */
    protected void resetSchema() {
        flyway.clean();
        flyway.migrate();
    }
}
