package com.dev.codearenaapi.controllers;

import com.dev.codearenaapi.dto.user.UserResponse;
import com.dev.codearenaapi.mappers.UserMapper;
import com.dev.codearenacommon.models.User;
import com.dev.codearenaapi.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getCurrentUser(Authentication authentication) {
        User user = userService.findUserByUsername(authentication.getName());
        return UserMapper.toUserResponse(user);
    }
}
