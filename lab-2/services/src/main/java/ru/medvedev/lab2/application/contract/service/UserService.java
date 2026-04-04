package ru.medvedev.lab2.application.contract.service;

import java.util.Set;

import ru.medvedev.lab2.application.contract.dto.UserDto;

public interface UserService {
    void createUser(UserDto dto);

    UserDto viewUser(String userId);

    void addFriend(String userId, String friendId);

    void removeFriend(String userId, String friendId);

    Set<UserDto> listFriends(String userId);
}
