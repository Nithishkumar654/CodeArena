package com.dev.codearenaapi.mappers;

import com.dev.codearenaapi.dto.auth.RegisterResponse;
import com.dev.codearenaapi.dto.user.UserResponse;
import com.dev.codearenacommon.models.User;

public final class UserMapper {
    private UserMapper() {}
    public static RegisterResponse toRegisterResponse(User user) {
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
