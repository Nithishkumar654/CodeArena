package com.dev.codearenacommon.models;

import com.dev.codearenacommon.models.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table (name = "users")
public class User extends BaseClass {
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, length = 20, unique = true)
    private String username;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(length = 254, nullable = false, unique = true)
    private String email;
    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.USER;
}
