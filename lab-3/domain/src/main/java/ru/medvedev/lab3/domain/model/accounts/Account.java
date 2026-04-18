package ru.medvedev.lab3.domain.model.accounts;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Account {

    private String id;
    private BigDecimal balance;
    private String ownerId;
}
