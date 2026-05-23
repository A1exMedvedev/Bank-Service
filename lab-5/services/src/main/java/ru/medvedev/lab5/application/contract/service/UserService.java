package ru.medvedev.lab5.application.contract.service;

import ru.medvedev.lab5.application.dto.request.CreateUserRequest;
import ru.medvedev.lab5.application.dto.response.UserResponse;
import ru.medvedev.lab5.domain.model.users.Role;

import java.util.List;
import java.util.Set;


public interface UserService {

    UserResponse createUser(CreateUserRequest request, Role role);

    UserResponse getUser(String userId);

    UserResponse getUserByLogin(String login);

    List<UserResponse> getAllUsers(String hairColor, String gender);

    Set<UserResponse> getFriends(String userId);

    void addFriendByLogin(String myLogin, String friendId);

    void removeFriendByLogin(String myLogin, String friendId);
}
