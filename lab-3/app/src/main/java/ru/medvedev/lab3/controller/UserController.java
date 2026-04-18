package ru.medvedev.lab3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.medvedev.lab3.application.contract.service.UserService;
import ru.medvedev.lab3.application.dto.request.CreateUserRequest;
import ru.medvedev.lab3.application.dto.response.UserResponse;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Управление пользователями и дружбой")
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать пользователя")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Пользователь создан"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные или пользователь уже существует")
    })
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Получить пользователя по ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Пользователь найден"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public UserResponse getUser(@PathVariable String userId) {
        return userService.getUser(userId);
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей с фильтрацией по цвету волос и полу")
    @ApiResponse(responseCode = "200", description = "Список пользователей")
    public List<UserResponse> getAllUsers(
        @RequestParam(required = false) String hairColor,
        @RequestParam(required = false) String gender) {
        return userService.getAllUsers(hairColor, gender);
    }

    @GetMapping("/{userId}/friends")
    @Operation(summary = "Получить друзей пользователя")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список друзей"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public Set<UserResponse> getFriends(@PathVariable String userId) {
        return userService.getFriends(userId);
    }

    @PostMapping("/{userId}/friends/{friendId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Добавить друга")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Друг добавлен"),
        @ApiResponse(responseCode = "400", description = "Нельзя добавить себя в друзья"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public void addFriend(@PathVariable String userId, @PathVariable String friendId) {
        userService.addFriend(userId, friendId);
    }

    @DeleteMapping("/{userId}/friends/{friendId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить друга")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Друг удалён"),
        @ApiResponse(responseCode = "400", description = "Нельзя удалить себя из друзей"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public void removeFriend(@PathVariable String userId, @PathVariable String friendId) {
        userService.removeFriend(userId, friendId);
    }
}
