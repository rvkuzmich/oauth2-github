package ru.kuzmich.oauth2github.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String providerId;

    @Column(nullable = false)
    private String provider;

    @Column(unique = true)
    private String email;

    private String name;

    private String login;

    @Column(length = 500)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createdDate;

    private LocalDateTime lastLoginDate;

    private boolean enabled = true;
}
