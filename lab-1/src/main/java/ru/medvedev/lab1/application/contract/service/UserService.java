package ru.medvedev.lab1.application.contract.service;

import ru.medvedev.lab1.application.contract.dto.UserDto;

public interface UserService {
    void createSystemAdmin(String callerId, UserDto dto);

    void updateSystemAdmin(String callerId, String userId, UserDto dto);

    void createWarehouseAdmin(String callerId, UserDto dto);

    void updateWarehouseAdmin(String callerId, String userId, UserDto dto);

    void createClient(String callerId, UserDto dto);

    void updateClient(String callerId, String userId, UserDto dto);

    void createShowroomManager(String callerId, UserDto dto);

    void updateShowroomManager(String callerId, String userId, UserDto dto);

    void deleteUser(String callerId, String userId);
}
