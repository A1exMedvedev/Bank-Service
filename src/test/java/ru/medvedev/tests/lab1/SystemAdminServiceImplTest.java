package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.SystemAdminCRUDServiceImpl;
import ru.medvedev.lab1.application.contract.dto.UserDto;
import ru.medvedev.lab1.application.contract.service.SystemAdminCRUDService;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

public class SystemAdminServiceImplTest {

    private SystemAdminCRUDService adminService;
    private ApplicationContext context;

    private final String ADMIN_ID = "admin-1";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        adminService = new SystemAdminCRUDServiceImpl(context);

        context.users().save(new SystemAdministrator(ADMIN_ID, "Главный"));
    }

    @Test
    void createUser_ShouldSuccess_WhenAdminCreatesManager() {
        UserDto dto = new UserDto("1", "Новый Менеджер");

        String newId = adminService.createShowroomManager(ADMIN_ID, dto);

        assertNotNull(newId);
        assertTrue(context.users().findById(newId).get() instanceof ShowroomManager);
    }

    @Test
    void deleteUser_ShouldSuccess_WhenTargetIsAnotherUser() {
        String targetId = "target-1";
        context.users().save(new Client(targetId, "Таргет"));

        adminService.deleteUser(ADMIN_ID, targetId);

        assertTrue(context.users().findById(targetId).isEmpty());
    }

    @Test
    void deleteUser_ShouldThrowException_WhenAdminDeletesHimself() {
        assertThrows(IllegalArgumentException.class, () -> adminService.deleteUser(ADMIN_ID, ADMIN_ID));
    }
}