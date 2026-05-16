package ru.medvedev.lab4.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.medvedev.lab4.application.contract.service.UserService;
import ru.medvedev.lab4.application.dto.response.UserResponse;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CLIENT','ADMIN')")
@Tag(name = "Users", description = "Операции пользователя над своими данными")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Получить информацию о себе")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Профиль пользователя"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нет нужной роли")
    })
    public UserResponse getCurrentUser(Authentication auth) {
        return userService.getUserByLogin(auth.getName());
    }

    @PostMapping("/me/friends/{friendId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Добавить пользователя в свои друзья")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Друг добавлен"),
        @ApiResponse(responseCode = "400", description = "Нельзя добавить себя или администратора в друзья"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нет нужной роли"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public void addFriend(@PathVariable String friendId, Authentication auth) {
        userService.addFriendByLogin(auth.getName(), friendId);
    }

    @DeleteMapping("/me/friends/{friendId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить пользователя из своих друзей")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Друг удалён"),
        @ApiResponse(responseCode = "401", description = "Не аутентифицирован"),
        @ApiResponse(responseCode = "403", description = "Нет нужной роли"),
        @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public void removeFriend(@PathVariable String friendId, Authentication auth) {
        userService.removeFriendByLogin(auth.getName(), friendId);
    }
}
