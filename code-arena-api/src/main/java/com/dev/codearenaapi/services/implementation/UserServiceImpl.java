package com.dev.codearenaapi.services.implementation;

import com.dev.codearenaapi.exceptions.DuplicateResourceException;
import com.dev.codearenacommon.exceptions.ResourceNotFoundException;
import com.dev.codearenacommon.models.User;
import com.dev.codearenacommon.models.enums.UserRole;
import com.dev.codearenacommon.repositories.UserRepository;
import com.dev.codearenaapi.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User createUser(
            String name,
            String username,
            String email,
            String passwordHash
    ) {
        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        if (existsUserByUsername(username))
            throw new DuplicateResourceException("Username already exists");

        if (existsUserByEmail(email))
            throw new DuplicateResourceException("Email already exists");

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordHash)
                .username(username)
                .role(UserRole.USER)
                .build();

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            if (e.getMostSpecificCause() instanceof SQLException sqlException
                    && "23505".equals(sqlException.getSQLState())) {
                throw new DuplicateResourceException("Username or email already exists");
            }
            throw e;
        }
    }

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public boolean existsUserByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsUserByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
