package com.leaderboard.service;

import com.leaderboard.dto.AuthResponse;
import com.leaderboard.dto.LoginRequest;
import com.leaderboard.dto.RegisterRequest;
import com.leaderboard.entity.AppUser;
import com.leaderboard.repository.AppUserRepository;
import com.leaderboard.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        Optional<AppUser> byUsername = appUserRepository.findByUsername(request.getUsername());
        if (byUsername.isPresent()) {
            throw new IllegalArgumentException("Username already in use");
        }
        Optional<AppUser> byEmail = appUserRepository.findByEmail(request.getEmail());
        if (byEmail.isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }

        AppUser user = AppUser.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();

        AppUser saved = appUserRepository.save(user);
        String token = jwtUtil.generateToken(saved.getId().toString(), saved.getUsername());

        return AuthResponse.builder()
                .token(token)
                .userId(saved.getId())
                .username(saved.getUsername())
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Optional<AppUser> userOpt = appUserRepository.findByUsername(request.getUsernameOrEmail());
        if (userOpt.isEmpty()) {
            userOpt = appUserRepository.findByEmail(request.getUsernameOrEmail());
        }
        AppUser user = userOpt.orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getId().toString(), user.getUsername());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .build();
    }
}


