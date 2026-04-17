package ru.medvedev.lab3.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.medvedev.lab3.application.contract.service.AccountService;
import ru.medvedev.lab3.application.dto.request.CreateAccountRequest;
import ru.medvedev.lab3.application.dto.request.MoneyRequest;
import ru.medvedev.lab3.application.dto.request.TransferRequest;
import ru.medvedev.lab3.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab3.application.dto.response.AccountResponse;
import ru.medvedev.lab3.config.GlobalExceptionHandler;
import ru.medvedev.lab3.domain.exception.EntityNotFoundException;
import ru.medvedev.lab3.domain.exception.InsufficientBalanceException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(GlobalExceptionHandler.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    @Test
    void createAccount_returns201() throws Exception {
        var req = new CreateAccountRequest("acc-1", "u1");
        var response = new AccountResponse("acc-1", new BigDecimal("0.00"), "u1");
        when(accountService.createAccount("u1", "acc-1")).thenReturn(response);

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("acc-1"))
            .andExpect(jsonPath("$.ownerId").value("u1"));
    }

    @Test
    void createAccount_ownerMissing_returns404() throws Exception {
        var req = new CreateAccountRequest("acc-1", "ghost");
        when(accountService.createAccount("ghost", "acc-1"))
            .thenThrow(new EntityNotFoundException("Пользователь не найден: ghost"));

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isNotFound());
    }

    @Test
    void getAccount_returns200() throws Exception {
        when(accountService.getAccount("acc-1"))
            .thenReturn(new AccountResponse("acc-1", new BigDecimal("100.00"), "u1"));

        mockMvc.perform(get("/api/accounts/acc-1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void getAllAccounts_returnsList() throws Exception {
        when(accountService.getAllAccounts()).thenReturn(List.of(
            new AccountResponse("acc-1", new BigDecimal("10.00"), "u1"),
            new AccountResponse("acc-2", new BigDecimal("20.00"), "u2")
        ));

        mockMvc.perform(get("/api/accounts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[1].id").value("acc-2"));
    }

    @Test
    void getAccountsByUserId_returnsFilteredList() throws Exception {
        when(accountService.getAccountsByUserId("u1")).thenReturn(List.of(
            new AccountResponse("acc-1", new BigDecimal("10.00"), "u1")
        ));

        mockMvc.perform(get("/api/accounts").param("userId", "u1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].ownerId").value("u1"));

        verify(accountService).getAccountsByUserId("u1");
    }

    @Test
    void deposit_returns204() throws Exception {
        doNothing().when(accountService).deposit(eq("acc-1"), any(BigDecimal.class));

        mockMvc.perform(post("/api/accounts/acc-1/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new MoneyRequest(new BigDecimal("50.00")))))
            .andExpect(status().isNoContent());
    }

    @Test
    void withdraw_insufficientBalance_returns400() throws Exception {
        doThrow(InsufficientBalanceException.of("acc-1", new BigDecimal("100"), new BigDecimal("10")))
            .when(accountService).withdraw(eq("acc-1"), any(BigDecimal.class));

        mockMvc.perform(post("/api/accounts/acc-1/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new MoneyRequest(new BigDecimal("100.00")))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void transfer_returns200WithTransferId() throws Exception {
        when(accountService.transfer(eq("acc-1"), eq("acc-2"), any(BigDecimal.class)))
            .thenReturn("transfer-xyz");

        var req = new TransferRequest("acc-1", "acc-2", new BigDecimal("30.00"));
        mockMvc.perform(post("/api/accounts/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.transferId").value("transfer-xyz"));
    }

    @Test
    void getOperations_filteredByType() throws Exception {
        var op = new AccountOperationResponse(
            "op-1", "DEPOSIT",
            new BigDecimal("50.00"), new BigDecimal("0.00"), new BigDecimal("50.00"),
            null, null, LocalDateTime.now(), "acc-1"
        );
        when(accountService.getOperations("acc-1", "DEPOSIT")).thenReturn(List.of(op));

        mockMvc.perform(get("/api/accounts/acc-1/operations").param("type", "DEPOSIT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
            .andExpect(jsonPath("$[0].accountId").value("acc-1"));

        verify(accountService).getOperations("acc-1", "DEPOSIT");
    }

    @Test
    void deposit_invalidAmount_returns400() throws Exception {
        String badJson = "{\"amount\":-10.00}";

        mockMvc.perform(post("/api/accounts/acc-1/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(badJson))
            .andExpect(status().isBadRequest());
    }
}
