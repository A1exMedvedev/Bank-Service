package ru.medvedev.lab3.application.mapper;

import ru.medvedev.lab3.application.dto.request.CreateUserRequest;
import ru.medvedev.lab3.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab3.application.dto.response.AccountResponse;
import ru.medvedev.lab3.application.dto.response.UserResponse;
import ru.medvedev.lab3.domain.model.accounts.Account;
import ru.medvedev.lab3.domain.model.accounts.AccountOperation;
import ru.medvedev.lab3.domain.model.users.User;


public final class DtoMapper {

    private DtoMapper() {}

    public static User toDomain(CreateUserRequest req) {
        return new User(
            req.id(), req.login(), req.fullName(),
            req.age(), req.gender(), req.hairColor()
        );
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(), user.getLogin(), user.getFullName(),
            user.getAge(), user.getGender(), user.getHairColor(),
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
