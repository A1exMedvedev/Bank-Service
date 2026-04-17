package ru.medvedev.lab3.application.contract.service;

import ru.medvedev.lab3.application.dto.request.CreateUserRequest;
import ru.medvedev.lab3.application.dto.response.UserResponse;

import java.util.List;
import java.util.Set;


public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUser(String userId);

    List<UserResponse> getAllUsers(String hairColor, String gender);

    Set<UserResponse> getFriends(String userId);

    void addFriend(String userId, String friendId);

    void removeFriend(String userId, String friendId);
}
