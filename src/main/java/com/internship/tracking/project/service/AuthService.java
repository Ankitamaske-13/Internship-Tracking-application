package com.internship.tracking.project.service;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.internship.tracking.project.dto.AuthRequest;
import com.internship.tracking.project.entity.User;
import com.internship.tracking.project.repository.UserRepository;
import com.internship.tracking.project.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(AuthRequest request) {

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

        return "User registered successfully";
    }

	/*
	 * public String login(AuthRequest request) {
	 * 
	 * User user = userRepository.findByEmail(request.getEmail()) .orElseThrow(() ->
	 * new RuntimeException("User not found"));
	 * 
	 * if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
	 * throw new RuntimeException("Invalid password"); }
	 * 
	 * return "Login successful"; }
	 */
    public String login(AuthRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return jwtService.generateToken(user.getEmail());
    }
}