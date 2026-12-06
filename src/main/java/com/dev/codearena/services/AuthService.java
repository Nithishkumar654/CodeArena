package com.dev.codearena.services;

import com.dev.codearena.dto.auth.LoginRequest;
import com.dev.codearena.dto.auth.RegisterRequest;
import com.dev.codearena.dto.auth.RegisterResponse;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
    void login(LoginRequest request);
}
