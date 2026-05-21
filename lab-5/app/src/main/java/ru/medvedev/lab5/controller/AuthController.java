package ru.medvedev.lab5.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.medvedev.lab5.application.abstraction.repository.UserRepository;
import ru.medvedev.lab5.application.dto.request.LoginRequest;
import ru.medvedev.lab5.application.dto.response.LoginResponse;
import ru.medvedev.lab5.domain.exception.EntityNotFoundException;
import ru.medvedev.lab5.security.JwtService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Аутентификация по логину/паролю с выдачей JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration-seconds}")
    private long expirationSeconds;

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Войти и получить JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Успешный вход"),
        @ApiResponse(responseCode = "401", description = "Неверный логин или пароль")
    })
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.login(), request.password()));

        String token = jwtService.issueToken(
            userRepository.findByLogin(auth.getName())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден")));

        return new LoginResponse(token, expirationSeconds, "Bearer");
    }
}
