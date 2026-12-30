package com.dev.codearenaapi.services.implementation;

import com.dev.codearenaapi.config.JwtProperties;
import com.dev.codearenaapi.dto.auth.LoginRequest;
import com.dev.codearenaapi.dto.auth.LoginResponse;
import com.dev.codearenaapi.dto.auth.RegisterRequest;
import com.dev.codearenaapi.dto.auth.RegisterResponse;
import com.dev.codearenacommon.exceptions.InvalidRequestException;
import com.dev.codearenaapi.mappers.UserMapper;
import com.dev.codearenacommon.models.User;
import com.dev.codearenaapi.security.JwtService;
import com.dev.codearenaapi.services.AuthService;
import com.dev.codearenaapi.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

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

        return UserMapper.toRegisterResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidRequestException("Password must not exceed 72 bytes");
        }
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.username(),
                        request.password()
                )
        );
        String accessToken = jwtService.generateToken(authentication);

        return new LoginResponse(
                accessToken, "Bearer", jwtProperties.expiration().toSeconds());
    }
}
