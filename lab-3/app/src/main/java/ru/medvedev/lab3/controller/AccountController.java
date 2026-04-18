package ru.medvedev.lab3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.medvedev.lab3.application.contract.service.AccountService;
import ru.medvedev.lab3.application.dto.request.CreateAccountRequest;
import ru.medvedev.lab3.application.dto.request.MoneyRequest;
import ru.medvedev.lab3.application.dto.request.TransferRequest;
import ru.medvedev.lab3.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab3.application.dto.response.AccountResponse;
import ru.medvedev.lab3.application.dto.response.TransferResponse;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Управление счетами и операциями")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать счёт")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Счёт создан"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные или счёт уже существует"),
        @ApiResponse(responseCode = "404", description = "Владелец не найден")
    })
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return accountService.createAccount(request.ownerUserId(), request.accountId());
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Получить счёт по ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Счёт найден"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public AccountResponse getAccount(@PathVariable String accountId) {
        return accountService.getAccount(accountId);
    }

    @GetMapping
    @Operation(summary = "Получить все счета")
    @ApiResponse(responseCode = "200", description = "Список всех счетов")
    public List<AccountResponse> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping(params = "userId")
    @Operation(summary = "Получить счета пользователя")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список счетов пользователя"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public List<AccountResponse> getAccountsByUserId(@RequestParam String userId) {
        return accountService.getAccountsByUserId(userId);
    }

    @PostMapping("/{accountId}/deposit")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Пополнить счёт")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Счёт пополнен"),
        @ApiResponse(responseCode = "400", description = "Некорректная сумма"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public void deposit(@PathVariable String accountId,
                        @Valid @RequestBody MoneyRequest request) {
        accountService.deposit(accountId, request.amount());
    }

    @PostMapping("/{accountId}/withdraw")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Снять со счёта")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Деньги сняты"),
        @ApiResponse(responseCode = "400", description = "Некорректная сумма или недостаточно средств"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public void withdraw(@PathVariable String accountId,
                         @Valid @RequestBody MoneyRequest request) {
        accountService.withdraw(accountId, request.amount());
    }

    @PostMapping("/transfer")
    @Operation(summary = "Перевод между счетами (комиссия: 0% свои, 3% друзья, 10% чужие)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Перевод выполнен"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные или недостаточно средств"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        String transferId = accountService.transfer(
            request.fromAccountId(), request.toAccountId(), request.amount());
        return new TransferResponse(transferId);
    }

    @GetMapping("/{accountId}/operations")
    @Operation(summary = "Получить историю операций по счёту (с фильтрацией по типу)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список операций"),
        @ApiResponse(responseCode = "400", description = "Неизвестный тип операции"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден")
    })
    public List<AccountOperationResponse> getOperations(
        @PathVariable String accountId,
        @RequestParam(required = false) String type) {
        return accountService.getOperations(accountId, type);
    }
}
