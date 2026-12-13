package dev.luis.lifetracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Arranca la aplicación completa contra un PostgreSQL real en Docker
 * (Testcontainers) y aplica las migraciones de Flyway.
 * Se salta automáticamente si no hay Docker disponible.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class LifeTrackerApplicationIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Test
    void contextLoads() {
    }
}
