package com.joyfe.music.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    @Bean
    @Profile("!test")
    public Clock systemClock() {
        return Clock.system(MADRID);
    }

    @Bean
    @Profile("test")
    public Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-11-02T09:00:00Z"), MADRID);
    }
}
