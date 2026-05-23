package ru.medvedev.lab5.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.medvedev.lab5.application.abstraction.repository.UserRepository;
import ru.medvedev.lab5.domain.model.users.Role;
import ru.medvedev.lab5.domain.model.users.User;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {

        if (userRepo.existsByLogin("boss")) return;

        userRepo.save(new User(
            UUID.randomUUID().toString(),
            "boss",
            passwordEncoder.encode("boss"),
            "Big Boss",
            30, "MALE", null,
            Role.ADMIN));
        log.info("Создан bootstrap-админ: boss/boss");
    }
}
