package ru.medvedev.lab3.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.medvedev.lab3.infrastructure.entity.AccountOperationEntity;
import ru.medvedev.lab3.infrastructure.entity.OperationTypeEntity;

import java.util.List;


public interface AccountOperationJpaRepository extends JpaRepository<AccountOperationEntity, String> {

    List<AccountOperationEntity> findByAccountId(String accountId);
    @Query("""
        SELECT o FROM AccountOperationEntity o
        WHERE o.accountId = :accountId
          AND (:type IS NULL OR o.type = :type)
        ORDER BY o.createdAt DESC
        """)
    List<AccountOperationEntity> findByAccountIdAndOptionalType(
        @Param("accountId") String accountId,
        @Param("type") OperationTypeEntity type);
}
