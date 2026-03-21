package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.UserServiceImpl;
import ru.medvedev.lab1.application.contract.dto.UserDto;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceImplTest {

    private UserServiceImpl userService;
    private ApplicationContext context;

    private final String ADMIN_ID = "admin-1";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        userService = new UserServiceImpl(context);

        context.users().save(new SystemAdministrator(ADMIN_ID, "Главный Админ"));
    }

    @Test
    void createShowroomManager_ShouldSuccess_WhenAdmin() {
        String newManagerId = "manager-99";
        UserDto dto = new UserDto(newManagerId, "Новый Менеджер");

        userService.createShowroomManager(ADMIN_ID, dto);

        assertTrue(context.users().findById(newManagerId).isPresent());
        assertTrue(context.users().findById(newManagerId).get() instanceof ShowroomManager);
        assertEquals("Новый Менеджер", context.users().findById(newManagerId).get().fullName());
    }

    @Test
    void createShowroomManager_ShouldThrowAccessDenied_WhenNotAdmin() {
        String clientId = "client-1";
        context.users().save(new Client(clientId, "Обычный Клиент"));

        UserDto dto = new UserDto("2", "Менеджер");

        assertThrows(AccessDeniedException.class, () -> userService.createShowroomManager(clientId, dto));
    }


    @Test
    void deleteUser_ShouldSuccess_WhenTargetIsAnotherUser() {
        String targetId = "target-1";
        context.users().save(new Client(targetId, "Таргет Клиент"));

        userService.deleteUser(ADMIN_ID, targetId);

        assertTrue(context.users().findById(targetId).isEmpty());
    }

    @Test
    void deleteUser_ShouldThrowException_WhenAdminDeletesHimself() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(ADMIN_ID, ADMIN_ID));
    }
}