package com.dev.codearena.services;

import com.dev.codearena.dto.auth.LoginRequest;
import com.dev.codearena.dto.auth.LoginResponse;
import com.dev.codearena.dto.auth.RegisterRequest;
import com.dev.codearena.dto.auth.RegisterResponse;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
}
