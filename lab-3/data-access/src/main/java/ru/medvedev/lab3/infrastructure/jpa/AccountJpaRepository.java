package ru.medvedev.lab3.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.medvedev.lab3.infrastructure.entity.AccountEntity;

import java.util.List;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, String> {

    List<AccountEntity> findByOwnerId(String ownerId);
}
