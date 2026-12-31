package com.mayeconcept.taskapi.model;

import com.mayeconcept.taskapi.common.persistence.BaseEntity;
import com.mayeconcept.taskapi.enums.UserRole;
import com.mayeconcept.taskapi.enums.UserStatus;

import jakarta.persistence.*;

import java.util.Locale;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role = UserRole.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.ACTIVE;

    protected User() {
    }

    public User(
            String name,
            String email,
            String passwordHash
    ) {
        this.name = name.strip();
        this.email = email.strip().toLowerCase(Locale.ROOT);
        this.password = passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }
}