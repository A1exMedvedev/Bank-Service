package ru.medvedev.lab4.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.medvedev.lab4.application.abstraction.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        return userRepo.findByLogin(login)
            .map(u -> User.withUsername(u.getLogin())
                .password(u.getPasswordHash())
                .authorities("ROLE_" + u.getRole().name())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Не найден: " + login));
    }
}
