package ru.medvedev.lab3.domain.model.users;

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
    private String fullName;
    private int age;
    private String gender;
    private String hairColor;
    private Set<String> friendIds = new HashSet<>();

    public User(String id, String login, String fullName, int age, String gender, String hairColor) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.hairColor = hairColor;
    }

    public boolean isFriendWith(String userId) {
        return friendIds.contains(userId);
    }
}
