package ru.medvedev.lab2.application.application.services;

import java.util.Set;
import java.util.stream.Collectors;

import ru.medvedev.lab2.application.abstraction.ApplicationContext;
import ru.medvedev.lab2.application.contract.dto.UserDto;
import ru.medvedev.lab2.application.contract.service.UserService;
import ru.medvedev.lab2.domain.exeptions.DomainValidationException;
import ru.medvedev.lab2.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab2.domain.model.users.User;

public class UserServiceImpl extends BaseService implements UserService {
    public UserServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public void createUser(UserDto dto) {
        context.transactionManager().inTransaction(() -> {
            if (context.users().findById(dto.id()).isPresent()) {
                throw new DomainValidationException("Пользователь с id=" + dto.id() + " уже существует");
            }
            User user = new User(dto.id(), dto.login(), dto.fullName(), dto.age(), dto.gender(), dto.hairColor());
            context.users().save(user);
            return null;
        });
    }

    @Override
    public UserDto viewUser(String userId) {
        return context.transactionManager().inTransaction(() -> context.users().findById(userId).map(u -> new UserDto(u.id(), u.login(), u.fullName(), u.age(), u.gender(), u.hairColor())).orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + userId)));
    }

    @Override
    public void addFriend(String userId, String friendId) {
        if (userId.equals(friendId)) {
            throw new DomainValidationException("Нельзя добавить себя в друзья");
        }
        context.transactionManager().inTransaction(() -> {
            User user = context.users().findById(userId).orElseThrow(() -> new EntityNotFoundException("Пользователь " +
                    "не найден: " + userId));
            User friend = context.users().findById(friendId).orElseThrow(() -> new EntityNotFoundException(
                    "Пользователь не найден: " + friendId));
            user.addFriend(friend);
            friend.addFriend(user);
            context.users().save(user);
            context.users().save(friend);
            return null;
        });
    }

    @Override
    public void removeFriend(String userId, String friendId) {
        if (userId.equals(friendId)) {
            throw new DomainValidationException("Нельзя удалить себя из друзей");
        }
        context.transactionManager().inTransaction(() -> {
            User user = context.users().findById(userId).orElseThrow(() -> new EntityNotFoundException("Пользователь " +
                    "не найден: " + userId));
            User friend = context.users().findById(friendId).orElseThrow(() -> new EntityNotFoundException(
                    "Пользователь не найден: " + friendId));
            user.removeFriend(friend);
            friend.removeFriend(user);
            context.users().save(user);
            context.users().save(friend);
            return null;
        });
    }

    @Override
    public Set<UserDto> listFriends(String userId) {
        return context.transactionManager().inTransaction(() -> {
            User user = context.users().findById(userId).orElseThrow(() -> new EntityNotFoundException("Пользователь " +
                    "не найден: " + userId));
            return user.friends().stream().map(f -> new UserDto(f.id(), f.login(), f.fullName(), f.age(), f.gender(),
                    f.hairColor())).collect(Collectors.toSet());
        });
    }
}
