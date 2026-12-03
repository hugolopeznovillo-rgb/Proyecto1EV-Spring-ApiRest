package com.joyfe.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

@Configuration
public class LibraryConfig {

    @Bean
    @Profile("dev")
    public Clock systemClock() {
        return Clock.system(ZoneId.of("Europe/Madrid"));
    }

    // Reloj fijo en test: 2 de noviembre de 2026, 10:00 en Madrid
    @Bean
    @Profile("test")
    public Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-11-02T09:00:00Z"), ZoneId.of("Europe/Madrid"));
    }
}
