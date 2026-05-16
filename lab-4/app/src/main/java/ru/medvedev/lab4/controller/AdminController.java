package ru.medvedev.lab4.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.medvedev.lab4.application.contract.service.AccountService;
import ru.medvedev.lab4.application.contract.service.UserService;
import ru.medvedev.lab4.application.dto.request.CreateUserRequest;
import ru.medvedev.lab4.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab4.application.dto.response.AccountResponse;
import ru.medvedev.lab4.application.dto.response.UserResponse;
import ru.medvedev.lab4.domain.model.users.Role;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Административные операции")
public class AdminController {

    private final UserService userService;
    private final AccountService accountService;

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать клиента")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Клиент создан"),
        @ApiResponse(responseCode = "400", description = "Невалидные данные / логин уже занят"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нужна роль ADMIN")
    })
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request, Role.CLIENT);
    }

    @PostMapping("/admins")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать администратора")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Админ создан"),
        @ApiResponse(responseCode = "400", description = "Невалидные данные / логин уже занят"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нужна роль ADMIN")
    })
    public UserResponse createAdmin(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request, Role.ADMIN);
    }

    @GetMapping("/users")
    @Operation(summary = "Получить всех пользователей с фильтрацией")
    public List<UserResponse> getAllUsers(
        @RequestParam(required = false) String hairColor,
        @RequestParam(required = false) String gender) {
        return userService.getAllUsers(hairColor, gender);
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "Получить пользователя по ID")
    public UserResponse getUser(@PathVariable String userId) {
        return userService.getUser(userId);
    }

    @GetMapping("/accounts")
    @Operation(summary = "Получить все счета")
    public List<AccountResponse> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/accounts/by-user/{userId}")
    @Operation(summary = "Получить счета пользователя по userId")
    public List<AccountResponse> getAccountsByUserId(@PathVariable String userId) {
        return accountService.getAccountsByUserId(userId);
    }

    @GetMapping("/accounts/{accountId}/operations")
    @Operation(summary = "Получить операции по счёту")
    public List<AccountOperationResponse> getOperations(
        @PathVariable String accountId,
        @RequestParam(required = false) String type) {
        return accountService.getOperations(accountId, type);
    }
}
