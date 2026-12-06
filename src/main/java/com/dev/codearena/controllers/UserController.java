package com.dev.codearena.controllers;

import com.dev.codearena.dto.user.UserResponse;
import com.dev.codearena.mappers.UserMapper;
import com.dev.codearena.models.User;
import com.dev.codearena.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
        User user = userService.getUserByUsername(authentication.getName());
        return UserMapper.toUserResponse(user);
    }
}
