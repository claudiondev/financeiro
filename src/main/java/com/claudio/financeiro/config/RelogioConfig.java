package com.claudio.financeiro.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class RelogioConfig {

    // Fuso explícito: o servidor roda em outro fuso e "hoje" mudaria antes da hora no Brasil
    @Bean
    Clock relogio(@Value("${app.timezone:America/Recife}") String fuso) {
        return Clock.system(ZoneId.of(fuso));
    }
}
