package com.example.studenttracker.service.impl;

import com.example.studenttracker.dto.auth.AuthResponse;
import com.example.studenttracker.dto.auth.LoginRequest;
import com.example.studenttracker.dto.auth.RegisterRequest;
import com.example.studenttracker.entity.User;
import com.example.studenttracker.enums.ApprovalStatus;
import com.example.studenttracker.enums.Role;
import com.example.studenttracker.exception.BadRequestException;
import com.example.studenttracker.repository.UserRepository;
import com.example.studenttracker.security.AppUserDetails;
import com.example.studenttracker.security.JwtService;
import com.example.studenttracker.service.AuthService;
import com.example.studenttracker.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final NotificationService notificationService;

    @Override
    public String register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        ApprovalStatus approvalStatus = request.getRole() == Role.PROFESSOR
                ? ApprovalStatus.PENDING
                : ApprovalStatus.APPROVED;

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .role(request.getRole())
                .approvalStatus(approvalStatus)
                .build();

        userRepository.save(user);

        if (request.getRole() == Role.PROFESSOR) {
            notificationService.notifyUser(
                    request.getEmail(),
                    request.getPhoneNumber(),
                    "Professor registration pending",
                    "Your professor registration is pending admin approval."
            );
            return "Professor registered successfully. Waiting for admin approval.";
        }

        return request.getRole().name() + " registered successfully.";
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (user.getRole() == Role.PROFESSOR && user.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Professor account is not approved yet");
        }

        String token = jwtService.generateToken(new AppUserDetails(user));

        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .approvalStatus(user.getApprovalStatus().name())
                .message("Login successful")
                .build();
    }
}
