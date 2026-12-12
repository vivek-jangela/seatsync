package com.seatsync.backend.service;

import com.seatsync.backend.dto.*;
import com.seatsync.backend.entity.User;
import com.seatsync.backend.repository.UserRepository;
import com.seatsync.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse signup(SignupRequest r) {
        if (userRepository.existsByEmail(r.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        User u = new User();
        u.setName(r.getName());
        u.setEmail(r.getEmail());
        u.setPassword(passwordEncoder.encode(r.getPassword()));
        userRepository.save(u);
        return new AuthResponse(jwtService.generateToken(u), u.getEmail(), u.getRole());
    }

    public AuthResponse login(LoginRequest r) {
        User u = userRepository.findByEmail(r.getEmail()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!passwordEncoder.matches(r.getPassword(), u.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new AuthResponse(jwtService.generateToken(u), u.getEmail(), u.getRole());
    }
}