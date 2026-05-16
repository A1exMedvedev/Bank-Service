package ru.medvedev.lab4.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.medvedev.lab4.application.contract.service.AccountService;
import ru.medvedev.lab4.application.dto.request.MoneyRequest;
import ru.medvedev.lab4.application.dto.request.TransferRequest;
import ru.medvedev.lab4.application.dto.response.AccountResponse;
import ru.medvedev.lab4.application.dto.response.TransferResponse;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CLIENT','ADMIN')")
@Tag(name = "Accounts", description = "Управление своими счетами и операциями")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать свой счёт")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Счёт создан"),
        @ApiResponse(responseCode = "400", description = "Счёт с таким id уже существует"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нет нужной роли"),
        @ApiResponse(responseCode = "404", description = "Локальный профиль не найден")
    })
    public AccountResponse createAccount(@RequestParam String accountId, Authentication auth) {
        return accountService.createAccountForLogin(auth.getName(), accountId);
    }

    @GetMapping
    @Operation(summary = "Получить свои счета")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список счетов"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нет нужной роли")
    })
    public List<AccountResponse> getMyAccounts(Authentication auth) {
        return accountService.getAccountsByLogin(auth.getName());
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Получить свой счёт по ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Счёт найден"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Это не ваш счёт"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public AccountResponse getAccount(@PathVariable String accountId, Authentication auth) {
        return accountService.getAccountForLogin(auth.getName(), accountId);
    }

    @PostMapping("/{accountId}/deposit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Пополнить свой счёт")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Зачислено"),
        @ApiResponse(responseCode = "400", description = "Сумма должна быть положительной"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Это не ваш счёт"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public void deposit(@PathVariable String accountId,
                        @Valid @RequestBody MoneyRequest request,
                        Authentication auth) {
        accountService.depositForLogin(auth.getName(), accountId, request.amount());
    }

    @PostMapping("/{accountId}/withdraw")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Снять со своего счёта")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Снято"),
        @ApiResponse(responseCode = "400", description = "Сумма должна быть положительной / Недостаточно средств"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Это не ваш счёт"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public void withdraw(@PathVariable String accountId,
                         @Valid @RequestBody MoneyRequest request,
                         Authentication auth) {
        accountService.withdrawForLogin(auth.getName(), accountId, request.amount());
    }

    @PostMapping("/transfer")
    @Operation(summary = "Перевод со своего счёта")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Перевод выполнен"),
        @ApiResponse(responseCode = "400", description = "Невалидные данные / Недостаточно средств"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Это не ваш счёт"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request,
                                     Authentication auth) {
        String transferId = accountService.transferForLogin(
            auth.getName(),
            request.fromAccountId(),
            request.toAccountId(),
            request.amount());
        return new TransferResponse(transferId);
    }
}
