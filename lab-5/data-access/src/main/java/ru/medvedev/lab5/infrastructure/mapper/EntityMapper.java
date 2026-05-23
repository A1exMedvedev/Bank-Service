package ru.medvedev.lab5.infrastructure.mapper;

import ru.medvedev.lab5.domain.model.accounts.Account;
import ru.medvedev.lab5.domain.model.accounts.AccountOperation;
import ru.medvedev.lab5.domain.model.accounts.OperationType;
import ru.medvedev.lab5.domain.model.users.User;
import ru.medvedev.lab5.infrastructure.entity.AccountEntity;
import ru.medvedev.lab5.infrastructure.entity.AccountOperationEntity;
import ru.medvedev.lab5.infrastructure.entity.OperationTypeEntity;
import ru.medvedev.lab5.infrastructure.entity.UserEntity;

import java.util.stream.Collectors;


public final class EntityMapper {

    private EntityMapper() {}

    public static User toDomain(UserEntity entity) {
        User user = new User(
            entity.getId(),
            entity.getLogin(),
            entity.getPasswordHash(),
            entity.getFullName(),
            entity.getAge(),
            entity.getGender(),
            entity.getHairColor(),
            entity.getRole()
        );

        user.setFriendIds(
            entity.getFriends().stream()
                .map(UserEntity::getId)
                .collect(Collectors.toSet())
        );
        return user;
    }

    public static UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setLogin(user.getLogin());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setFullName(user.getFullName());
        entity.setAge(user.getAge());
        entity.setGender(user.getGender());
        entity.setHairColor(user.getHairColor());
        entity.setRole(user.getRole());
        return entity;
    }

    public static Account toDomain(AccountEntity entity) {
        return new Account(entity.getId(), entity.getBalance(), entity.getOwnerId());
    }

    public static AccountEntity toEntity(Account account) {
        return new AccountEntity(account.getId(), account.getBalance(), account.getOwnerId());
    }

    public static AccountOperation toDomain(AccountOperationEntity entity) {
        return new AccountOperation(
            entity.getId(),
            toDomain(entity.getType()),
            entity.getDelta(),
            entity.getCommission(),
            entity.getBaseAmount(),
            entity.getCounterAccountId(),
            entity.getTransferId(),
            entity.getCreatedAt(),
            entity.getAccountId()
        );
    }

    public static AccountOperationEntity toEntity(AccountOperation op) {
        return new AccountOperationEntity(
            op.getId(),
            toEntity(op.getType()),
            op.getDelta(),
            op.getCommission(),
            op.getBaseAmount(),
            op.getCounterAccountId(),
            op.getTransferId(),
            op.getCreatedAt(),
            op.getAccountId()
        );
    }

    public static OperationType toDomain(OperationTypeEntity type) {
        return type == null ? null : OperationType.valueOf(type.name());
    }

    public static OperationTypeEntity toEntity(OperationType type) {
        return type == null ? null : OperationTypeEntity.valueOf(type.name());
    }
}
