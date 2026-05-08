package ru.medvedev.lab4.application.application.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.medvedev.lab4.application.abstraction.repository.UserRepository;
import ru.medvedev.lab4.application.contract.service.UserService;
import ru.medvedev.lab4.application.dto.request.CreateUserRequest;
import ru.medvedev.lab4.application.dto.response.UserResponse;
import ru.medvedev.lab4.application.mapper.DtoMapper;
import ru.medvedev.lab4.domain.exception.DomainValidationException;
import ru.medvedev.lab4.domain.exception.EntityNotFoundException;
import ru.medvedev.lab4.domain.model.users.Role;
import ru.medvedev.lab4.domain.model.users.User;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(CreateUserRequest request, Role role) {
        if (userRepo.existsById(request.id())) {
            throw new DomainValidationException(
                "Пользователь с id=%s уже существует".formatted(request.id()));
        }
        if (userRepo.existsByLogin(request.login())) {
            throw new DomainValidationException(
                "Логин '%s' уже занят".formatted(request.login()));
        }
        String hash = passwordEncoder.encode(request.password());
        User user = DtoMapper.toDomain(request, role, hash);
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
    public UserResponse getUserByLogin(String login) {
        User user = userRepo.findByLogin(login)
            .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + login));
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
    public void addFriendByLogin(String myLogin, String friendId) {
        User me = userRepo.findByLogin(myLogin)
            .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + myLogin));
        User friend = userRepo.findById(friendId)
            .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + friendId));
        if (me.getId().equals(friend.getId())) {
            throw new DomainValidationException("Нельзя добавить себя в друзья");
        }
        if (me.isAdmin() || friend.isAdmin()) {
            throw new DomainValidationException("Администратор не может иметь друзей");
        }
        userRepo.addFriendship(me.getId(), friend.getId());
        userRepo.addFriendship(friend.getId(), me.getId());
    }

    @Override
    public void removeFriendByLogin(String myLogin, String friendId) {
        User me = userRepo.findByLogin(myLogin)
            .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден: " + myLogin));
        if (!userRepo.existsById(friendId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + friendId);
        }
        if (me.getId().equals(friendId)) {
            throw new DomainValidationException("Нельзя удалить себя из друзей");
        }
        userRepo.removeFriendship(me.getId(), friendId);
        userRepo.removeFriendship(friendId, me.getId());
    }
}
