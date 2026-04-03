package ru.medvedev.lab2.domain.model.users;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Entity
@Table(name = "bank_users")
@Getter
@Accessors(fluent = true)
@EqualsAndHashCode(of = "id")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
    @Id
    @Column(name = "id", nullable = false, length = 64)
    private String id;
    @Column(name = "login", nullable = false, unique = true, length = 64)
    private String login;
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;
    @Column(name = "age", nullable = false)
    private int age;
    @Column(name = "gender", nullable = false, length = 32)
    private String gender;
    @Column(name = "hair_color", nullable = false, length = 64)
    private String hairColor;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_friends", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns =
    @JoinColumn(name = "friend_id"))
    private Set<User> friends = new HashSet<>();

    public User(String id, String login, String fullName, int age, String gender, String hairColor) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.hairColor = hairColor;
    }

    public void addFriend(User friend) {
        friends.add(friend);
    }

    public void removeFriend(User friend) {
        friends.remove(friend);
    }

    public boolean isFriendWith(User other) {
        return friends.contains(other);
    }
}
