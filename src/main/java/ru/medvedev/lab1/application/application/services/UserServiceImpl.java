package ru.medvedev.lab1.application.application.services;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.contract.dto.UserDto;
import ru.medvedev.lab1.application.contract.service.UserService;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;

public class UserServiceImpl extends BaseService implements UserService {
    public UserServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public void createSystemAdmin(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        SystemAdministrator user = new SystemAdministrator(dto.id(), dto.fullName());
        context.users().save(user);
    }

    @Override
    public void updateSystemAdmin(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        SystemAdministrator user = new SystemAdministrator(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public void createWarehouseAdmin(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        WarehouseAdministrator user = new WarehouseAdministrator(dto.id(), dto.fullName());
        context.users().save(user);
    }

    @Override
    public void updateWarehouseAdmin(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        WarehouseAdministrator user = new WarehouseAdministrator(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public void createClient(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        Client user = new Client(dto.id(), dto.fullName());
        context.users().save(user);
    }

    @Override
    public void updateClient(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        Client user = new Client(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public void createShowroomManager(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        ShowroomManager user = new ShowroomManager(dto.id(), dto.fullName());
        context.users().save(user);
    }

    @Override
    public void updateShowroomManager(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        ShowroomManager user = new ShowroomManager(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public void deleteUser(String callerId, String userId) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (callerId.equals(userId)) {
            throw new IllegalArgumentException("Администратор не может удалить сам себя!");
        }
        context.users().deleteById(userId);
    }
}
