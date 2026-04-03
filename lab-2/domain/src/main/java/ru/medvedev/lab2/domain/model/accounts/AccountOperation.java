package ru.medvedev.lab2.domain.model.accounts;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.*;
import lombok.experimental.Accessors;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

@Entity
@Table(name = "account_operations")
@Getter
@Accessors(fluent = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class AccountOperation {
    @Id
    @Column(name = "id", nullable = false, length = 64)
    private String id;
    @Enumerated
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "operation_type", nullable = false)
    private OperationType type;
    @Column(name = "delta", nullable = false, precision = 19, scale = 2)
    private BigDecimal delta;
    @Column(name = "commission", nullable = false, precision = 19, scale = 2)
    private BigDecimal commission;
    @Column(name = "base_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal baseAmount;
    @Column(name = "counter_account_id", nullable = true, length = 64)
    private String counterAccountId;
    @Column(name = "transfer_id", nullable = true, length = 64)
    private String transferId;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;
}
