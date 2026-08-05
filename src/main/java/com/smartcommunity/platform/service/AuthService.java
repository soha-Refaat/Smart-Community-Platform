package com.smartcommunity.platform.service;

import com.smartcommunity.platform.dto.AuthResponse;
import com.smartcommunity.platform.dto.LoginRequest;
import com.smartcommunity.platform.dto.RegisterRequest;
import jakarta.validation.Valid;


public interface AuthService {
    AuthResponse register(@Valid RegisterRequest request);

    AuthResponse login(@Valid LoginRequest request);
}
