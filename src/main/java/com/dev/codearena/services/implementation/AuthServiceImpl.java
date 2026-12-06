package com.dev.codearena.services.implementation;

import com.dev.codearena.dto.auth.LoginRequest;
import com.dev.codearena.dto.auth.RegisterRequest;
import com.dev.codearena.dto.auth.RegisterResponse;
import com.dev.codearena.exceptions.InvalidRequestException;
import com.dev.codearena.models.User;
import com.dev.codearena.services.AuthService;
import com.dev.codearena.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Override
    public RegisterResponse register(RegisterRequest request) {
        String name = request.name().trim();
        String username = request.username();
        String password = request.password();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidRequestException("Password must not exceed 72 bytes");
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = userService.createUser(name, username, email, passwordHash);

        return new RegisterResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    @Override
    public void login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidRequestException("Password must not exceed 72 bytes");
        }
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.username(),
                        request.password()
                )
        );
    }
}
