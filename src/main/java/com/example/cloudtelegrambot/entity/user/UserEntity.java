package com.example.cloudtelegrambot.entity.user;

import com.example.cloudtelegrambot.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "`users`")
@EqualsAndHashCode(callSuper = true)
public class UserEntity extends BaseEntity<Long> {
    @Id
    private Long id;

    @Column(unique = true)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType userType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserAction userAction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    private String password;

    private boolean is_register;

    private int mediaCount;

    private String step;
}
