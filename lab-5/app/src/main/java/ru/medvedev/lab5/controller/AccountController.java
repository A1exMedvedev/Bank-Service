package ru.medvedev.lab5.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.medvedev.lab5.application.contract.service.AccountService;
import ru.medvedev.lab5.application.dto.request.MoneyRequest;
import ru.medvedev.lab5.application.dto.request.TransferRequest;
import ru.medvedev.lab5.application.dto.response.AccountResponse;
import ru.medvedev.lab5.application.dto.response.TransferResponse;
import ru.medvedev.lab5.kafka.CurrencyService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CLIENT','ADMIN')")
@Validated
@Tag(name = "Accounts", description = "Управление своими счетами и операциями")
public class AccountController {

    private final AccountService accountService;
    private final CurrencyService currencyService;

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

    @GetMapping("/{accountId}/balance")
    @Operation(summary = "Баланс счёта в выбранной валюте",
               description = "Конвертирует рублёвый баланс по актуальному курсу. " +
                             "Курс берётся из кэша или запрашивается у rates-service через Kafka. " +
                             "Если rates-service недоступен — возвращает 404.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Баланс в указанной валюте"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Это не ваш счёт"),
        @ApiResponse(responseCode = "404", description = "Счёт не найден или курс недоступен")
    })
    public Map<String, Object> getBalanceInCurrency(
        @PathVariable String accountId,
        @Parameter(description = "Трёхбуквенный код валюты: USD, EUR, CNY, GBP, RUB")
        @RequestParam(defaultValue = "RUB")
        @Pattern(regexp = "^[A-Za-z]{3}$",
                 message = "Код валюты должен состоять ровно из 3 латинских букв (ISO 4217)")
        String currency,
        Authentication auth) {

        AccountResponse account = accountService.getAccountForLogin(auth.getName(), accountId);
        String cur = currency.toUpperCase();
        BigDecimal converted = currencyService.convertFromRub(account.balance(), cur);

        return Map.of(
            "accountId", accountId,
            "balanceRub", account.balance(),
            "currency", cur,
            "balance", converted
        );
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
