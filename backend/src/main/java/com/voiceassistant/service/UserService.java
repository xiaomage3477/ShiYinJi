package com.voiceassistant.service;

import com.voiceassistant.dto.LoginRequest;
import com.voiceassistant.dto.LoginResponse;
import com.voiceassistant.entity.User;
import com.voiceassistant.util.Result;

public interface UserService {
    Result<LoginResponse> login(LoginRequest request);
    Result<LoginResponse> register(LoginRequest request);
    User getUserByUsername(String username);
    User getUserById(Long id);
}
