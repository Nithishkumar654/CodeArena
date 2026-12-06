package com.dev.codearena.services;

import com.dev.codearena.models.User;

public interface UserService {
    User createUser(String name, String username, String email, String passwordHash);
    User getUserByEmail(String email);
    User getUserByUsername(String username);
    boolean existsUserByUsername(String username);
    boolean existsUserByEmail(String email);
}
