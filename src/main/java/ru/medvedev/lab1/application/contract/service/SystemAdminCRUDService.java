package ru.medvedev.lab1.application.contract.service;

import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.application.contract.dto.UserDto;

public interface SystemAdminCRUDService {
    String createCar(String callerId, CarDto dto);
    void updateCar(String callerId, String carId, CarDto dto);
    void deleteCar(String callerId, String carId);

    String createComponent(String callerId, ComponentDto dto);
    void updateComponent(String callerId, String componentId, ComponentDto dto);
    void deleteComponent(String callerId, String componentId);

    String createSystemAdmin(String callerId, UserDto dto);
    void updateSystemAdmin(String callerId, String userId, UserDto dto);
    String createWarehouseAdmin(String callerId, UserDto dto);
    void updateWarehouseAdmin(String callerId, String userId, UserDto dto);
    String createClient(String callerId, UserDto dto);
    void updateClient(String callerId, String userId, UserDto dto);
    String createShowroomManager(String callerId, UserDto dto);
    void updateShowroomManager(String callerId, String userId, UserDto dto);
    void deleteUser(String callerId, String userId);

    void deleteOrder(String callerId, String orderId);
}
