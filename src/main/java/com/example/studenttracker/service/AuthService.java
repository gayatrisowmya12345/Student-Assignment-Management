package com.example.studenttracker.service;

import com.example.studenttracker.dto.auth.AuthResponse;
import com.example.studenttracker.dto.auth.LoginRequest;
import com.example.studenttracker.dto.auth.RegisterRequest;

public interface AuthService {
    String register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
