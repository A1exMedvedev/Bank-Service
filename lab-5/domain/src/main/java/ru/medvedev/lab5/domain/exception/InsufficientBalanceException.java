package ru.medvedev.lab5.domain.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {

    private InsufficientBalanceException(String message) {
        super(message);
    }

    public static InsufficientBalanceException of(String accountId, BigDecimal needed, BigDecimal actual) {
        return new InsufficientBalanceException(
            "Недостаточно средств на счёте %s: требуется %s, доступно %s"
                .formatted(accountId, needed.toPlainString(), actual.toPlainString())
        );
    }
}
