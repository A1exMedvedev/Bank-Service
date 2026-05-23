package ru.medvedev.lab5.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EntityScan("ru.medvedev.lab5.infrastructure.entity")
@EnableJpaRepositories("ru.medvedev.lab5.infrastructure.jpa")
public class JpaConfig {
}
