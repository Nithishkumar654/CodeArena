package com.dev.codearena.mappers;

import com.dev.codearena.dto.auth.RegisterResponse;
import com.dev.codearena.dto.user.UserResponse;
import com.dev.codearena.models.User;

public final class UserMapper {
    private UserMapper() {}
    public static RegisterResponse toRegisterReponse(User user) {
        return new RegisterResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
