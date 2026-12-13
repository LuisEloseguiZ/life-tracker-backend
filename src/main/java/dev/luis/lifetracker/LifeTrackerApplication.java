package dev.luis.lifetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling   // activa los métodos @Scheduled (p. ej. SpotifySyncJob)
public class LifeTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LifeTrackerApplication.class, args);
    }
}
