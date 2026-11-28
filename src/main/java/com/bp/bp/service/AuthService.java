package com.bp.bp.service;

import com.bp.bp.dto.LoginRequest;
import com.bp.bp.dto.RegisterRequest;
import com.bp.bp.dto.UserResponse;
import com.bp.bp.model.User;
import com.bp.bp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request) {
        if (request.email() == null || request.email().isBlank()
                || request.password() == null || request.password().length() < 6) {
            throw new IllegalArgumentException("Email is required and password must be at least 6 characters");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("That email is already registered");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail());
    }

    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}