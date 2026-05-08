package ru.medvedev.lab4.domain.model.accounts;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class AccountOperation {

    private String id;
    private OperationType type;
    private BigDecimal delta;
    private BigDecimal commission;
    private BigDecimal baseAmount;
    private String counterAccountId;
    private String transferId;
    private LocalDateTime createdAt;
    private String accountId;
}
