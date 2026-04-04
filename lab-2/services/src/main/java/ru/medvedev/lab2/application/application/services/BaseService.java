package ru.medvedev.lab2.application.application.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import ru.medvedev.lab2.application.abstraction.ApplicationContext;
import ru.medvedev.lab2.domain.exeptions.DomainValidationException;

public abstract class BaseService {
    protected final ApplicationContext context;

    protected BaseService(ApplicationContext context) {
        this.context = context;
    }

    protected BigDecimal requirePositiveAmount(BigDecimal amount) {
        if (amount == null) {
            throw new DomainValidationException("Сумма не может быть пустой");
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        if (scaled.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("Сумма должна быть > 0");
        }
        return scaled;
    }

    protected BigDecimal scale2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    protected BigDecimal commissionAmount(BigDecimal amount, int percent) {
        BigDecimal scaledAmount = requirePositiveAmount(amount);
        if (percent == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return scaledAmount.multiply(BigDecimal.valueOf(percent)).divide(BigDecimal.valueOf(100), 2,
                RoundingMode.HALF_UP);
    }
}
