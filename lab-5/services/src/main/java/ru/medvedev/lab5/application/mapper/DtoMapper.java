package ru.medvedev.lab5.application.mapper;

import ru.medvedev.lab5.application.dto.request.CreateUserRequest;
import ru.medvedev.lab5.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab5.application.dto.response.AccountResponse;
import ru.medvedev.lab5.application.dto.response.UserResponse;
import ru.medvedev.lab5.domain.model.accounts.Account;
import ru.medvedev.lab5.domain.model.accounts.AccountOperation;
import ru.medvedev.lab5.domain.model.users.Role;
import ru.medvedev.lab5.domain.model.users.User;


public final class DtoMapper {

    private DtoMapper() {}

    public static User toDomain(CreateUserRequest req, Role role, String passwordHash) {
        return new User(
            req.id(), req.login(), passwordHash, req.fullName(),
            req.age(), req.gender(), req.hairColor(),
            role != null ? role : Role.CLIENT
        );
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(), user.getLogin(), user.getFullName(),
            user.getAge(), user.getGender(), user.getHairColor(),
            user.getRole() != null ? user.getRole().name() : Role.CLIENT.name(),
            user.getFriendIds()
        );
    }

    public static AccountResponse toResponse(Account account) {
        return new AccountResponse(
            account.getId(), account.getBalance(), account.getOwnerId()
        );
    }

    public static AccountOperationResponse toResponse(AccountOperation op) {
        return new AccountOperationResponse(
            op.getId(), op.getType().name(),
            op.getDelta(), op.getCommission(), op.getBaseAmount(),
            op.getCounterAccountId(), op.getTransferId(),
            op.getCreatedAt(), op.getAccountId()
        );
    }
}
