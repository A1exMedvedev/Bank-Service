package ru.medvedev.lab5.domain.model.users;

import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User {

    private String id;
    private String login;
    private String passwordHash;
    private String fullName;
    private int age;
    private String gender;
    private String hairColor;
    private Role role = Role.CLIENT;
    private Set<String> friendIds = new HashSet<>();

    public User(String id, String login, String passwordHash, String fullName,
                int age, String gender, String hairColor, Role role) {
        this.id = id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.hairColor = hairColor;
        this.role = role != null ? role : Role.CLIENT;
    }

    public boolean isFriendWith(String userId) {
        return friendIds.contains(userId);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
