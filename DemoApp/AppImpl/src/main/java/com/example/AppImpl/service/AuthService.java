package com.example.AppImpl.service;

import com.example.AppImpl.dto.AuthRequest;
import com.example.AppImpl.dto.AuthResponse;
import com.example.AppImpl.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);

    AuthResponse login(AuthRequest request);
}