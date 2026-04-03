package ru.medvedev.lab2.domain.model.accounts;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import ru.medvedev.lab2.domain.model.users.User;

@Entity
@Table(name = "accounts")
@Getter
@Accessors(fluent = true)
@EqualsAndHashCode(of = "id")
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Account {
    @Id
    @Column(name = "id", nullable = false, length = 64)
    private String id;
    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<AccountOperation> operations = new ArrayList<>();

    public Account(String id, BigDecimal balance, User owner) {
        this.id = id;
        this.balance = balance;
        this.owner = owner;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public void addOperation(AccountOperation operation) {
        operations.add(operation);
    }
}
