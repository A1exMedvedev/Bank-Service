package ru.medvedev.lab3.infrastructure.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account_operations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class AccountOperationEntity {

    @Id
    @Column(name = "id")
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private OperationTypeEntity type;

    @Column(name = "delta", nullable = false, precision = 19, scale = 2)
    private BigDecimal delta;

    @Column(name = "commission", nullable = false, precision = 19, scale = 2)
    private BigDecimal commission;

    @Column(name = "base_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "counter_account_id")
    private String counterAccountId;

    @Column(name = "transfer_id")
    private String transferId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "account_id", nullable = false)
    private String accountId;
}
