package ru.medvedev.lab3.application.application.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.medvedev.lab3.application.abstraction.repository.UserRepository;
import ru.medvedev.lab3.application.contract.service.UserService;
import ru.medvedev.lab3.application.dto.request.CreateUserRequest;
import ru.medvedev.lab3.application.dto.response.UserResponse;
import ru.medvedev.lab3.application.mapper.DtoMapper;
import ru.medvedev.lab3.domain.exception.DomainValidationException;
import ru.medvedev.lab3.domain.exception.EntityNotFoundException;
import ru.medvedev.lab3.domain.model.users.User;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepo.existsById(request.id())) {
            throw new DomainValidationException(
                "Пользователь с id=%s уже существует".formatted(request.id()));
        }
        User user = DtoMapper.toDomain(request);
        userRepo.save(user);
        return DtoMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(String userId) {
        User user = userRepo.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + userId));
        return DtoMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(String hairColor, String gender) {
        return userRepo.findAllByFilters(hairColor, gender).stream()
            .map(DtoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Set<UserResponse> getFriends(String userId) {
        if (!userRepo.existsById(userId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }
        return userRepo.findFriendsByUserId(userId).stream()
            .map(DtoMapper::toResponse)
            .collect(Collectors.toSet());
    }

    @Override
    public void addFriend(String userId, String friendId) {
        if (userId.equals(friendId)) {
            throw new DomainValidationException("Нельзя добавить себя в друзья");
        }
        if (!userRepo.existsById(userId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }
        if (!userRepo.existsById(friendId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + friendId);
        }

        userRepo.addFriendship(userId, friendId);
        userRepo.addFriendship(friendId, userId);
    }

    @Override
    public void removeFriend(String userId, String friendId) {
        if (userId.equals(friendId)) {
            throw new DomainValidationException("Нельзя удалить себя из друзей");
        }
        if (!userRepo.existsById(userId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }
        if (!userRepo.existsById(friendId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + friendId);
        }

        userRepo.removeFriendship(userId, friendId);
        userRepo.removeFriendship(friendId, userId);
    }
}
