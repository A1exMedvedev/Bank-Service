package ru.medvedev.lab2.domain.exeptions;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }

    public static InsufficientBalanceException of(String accountId, BigDecimal needed, BigDecimal actual) {
        return new InsufficientBalanceException("Недостаточно средств на счёте " + accountId + ": нужно " + needed +
                ", доступно " + actual);
    }
}
