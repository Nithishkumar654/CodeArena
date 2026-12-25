package com.dev.codearenaapi.services;

import com.dev.codearenacommon.models.User;

public interface UserService {
    User createUser(String name, String username, String email, String passwordHash);
    User findUserByEmail(String email);
    User findUserByUsername(String username);
    boolean existsUserByUsername(String username);
    boolean existsUserByEmail(String email);
}
