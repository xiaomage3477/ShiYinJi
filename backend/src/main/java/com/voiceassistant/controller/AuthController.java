package com.voiceassistant.controller;

import com.voiceassistant.dto.LoginRequest;
import com.voiceassistant.dto.LoginResponse;
import com.voiceassistant.entity.User;
import com.voiceassistant.service.UserService;
import com.voiceassistant.util.JwtUtil;
import com.voiceassistant.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @PostMapping("/register")
    public Result<LoginResponse> register(@Valid @RequestBody LoginRequest request) {
        return userService.register(request);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserByUsername(username);
        user.setPassword(null);
        return Result.success(user);
    }
}
