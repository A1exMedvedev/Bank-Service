package ru.medvedev.lab1.application.application.services;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.users.User;

public abstract class BaseService {
    protected final ApplicationContext context;

    protected BaseService(ApplicationContext context) {
        this.context = context;
    }

    protected User requireAnyRole(String callerId, Class<?>... allowedRoles) {
        User user = context.users().findById(callerId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + callerId));

        for (Class<?> role : allowedRoles) {
            if (role.isInstance(user)) return user;
        }

        throw new AccessDeniedException("У пользователя " + user.fullName() + " нет прав на эту операцию!");
    }
}
