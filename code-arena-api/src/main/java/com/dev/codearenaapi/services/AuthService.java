package com.dev.codearenaapi.services;

import com.dev.codearenaapi.dto.auth.LoginRequest;
import com.dev.codearenaapi.dto.auth.LoginResponse;
import com.dev.codearenaapi.dto.auth.RegisterRequest;
import com.dev.codearenaapi.dto.auth.RegisterResponse;

public interface AuthService {
    RegisterResponse register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
}
