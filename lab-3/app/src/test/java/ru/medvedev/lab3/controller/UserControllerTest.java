package ru.medvedev.lab3.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.medvedev.lab3.application.contract.service.UserService;
import ru.medvedev.lab3.application.dto.request.CreateUserRequest;
import ru.medvedev.lab3.application.dto.response.UserResponse;
import ru.medvedev.lab3.config.GlobalExceptionHandler;
import ru.medvedev.lab3.domain.exception.DomainValidationException;
import ru.medvedev.lab3.domain.exception.EntityNotFoundException;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void createUser_returns201() throws Exception {
        var request = new CreateUserRequest("u1", "ivan", "Иван Иванов", 25, "MALE", "BLACK");
        var response = new UserResponse("u1", "ivan", "Иван Иванов", 25, "MALE", "BLACK", Set.of());
        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("u1"))
            .andExpect(jsonPath("$.login").value("ivan"))
            .andExpect(jsonPath("$.age").value(25));

        verify(userService).createUser(any(CreateUserRequest.class));
    }

    @Test
    void createUser_invalidBody_returns400() throws Exception {
        String badJson = "{\"id\":\"\",\"login\":\"ivan\",\"fullName\":\"Иван\",\"age\":25}";

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(badJson))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getUser_returns200() throws Exception {
        var response = new UserResponse("u1", "ivan", "Иван", 25, "MALE", "BLACK", Set.of());
        when(userService.getUser("u1")).thenReturn(response);

        mockMvc.perform(get("/api/users/u1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("u1"))
            .andExpect(jsonPath("$.login").value("ivan"));
    }

    @Test
    void getUser_notFound_returns404() throws Exception {
        when(userService.getUser("missing"))
            .thenThrow(new EntityNotFoundException("Пользователь не найден: missing"));

        mockMvc.perform(get("/api/users/missing"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getAllUsers_withFilters_passesParamsToService() throws Exception {
        var u = new UserResponse("u1", "ivan", "Иван", 25, "MALE", "BLACK", Set.of());
        when(userService.getAllUsers("BLACK", "MALE")).thenReturn(List.of(u));

        mockMvc.perform(get("/api/users").param("hairColor", "BLACK").param("gender", "MALE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("u1"))
            .andExpect(jsonPath("$[0].hairColor").value("BLACK"));

        verify(userService).getAllUsers("BLACK", "MALE");
    }

    @Test
    void getFriends_returnsSet() throws Exception {
        var friend = new UserResponse("u2", "petr", "Пётр", 30, "MALE", "BROWN", Set.of());
        when(userService.getFriends("u1")).thenReturn(Set.of(friend));

        mockMvc.perform(get("/api/users/u1/friends"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("u2"));
    }

    @Test
    void addFriend_returns204() throws Exception {
        doNothing().when(userService).addFriend("u1", "u2");

        mockMvc.perform(post("/api/users/u1/friends/u2"))
            .andExpect(status().isNoContent());

        verify(userService).addFriend("u1", "u2");
    }

    @Test
    void addFriend_selfReferencing_returns400() throws Exception {
        doThrow(new DomainValidationException("Нельзя добавить себя в друзья"))
            .when(userService).addFriend(eq("u1"), eq("u1"));

        mockMvc.perform(post("/api/users/u1/friends/u1"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void removeFriend_userMissing_returns404() throws Exception {
        doThrow(new EntityNotFoundException("Пользователь не найден: u1"))
            .when(userService).removeFriend(anyString(), anyString());

        mockMvc.perform(delete("/api/users/u1/friends/u2"))
            .andExpect(status().isNotFound());
    }
}
