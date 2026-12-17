package com.learning.taskapi.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning.taskapi.dto.AuthResponse;
import com.learning.taskapi.dto.LoginRequest;
import com.learning.taskapi.dto.RegisterRequest;
import com.learning.taskapi.dto.UserResponse;
import com.learning.taskapi.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(value = "/register")
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return userService.register(request);
    }

    @PostMapping(value = "/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request){
        return userService.login(request);
    }
}
