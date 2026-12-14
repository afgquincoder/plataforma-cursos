package co.forja.shared;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfig {

    /** Reloj inyectable: permite probar rachas y fechas sin depender de la hora real. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
