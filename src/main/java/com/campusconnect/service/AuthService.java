package com.campusconnect.service;

import com.campusconnect.dto.LoginRequest;
import com.campusconnect.dto.LoginResponse;
import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.RegisterResponse;
import com.campusconnect.entity.Role;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public RegisterResponse register(RegisterRequest request) {
        String email = request.getEmail().trim();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException("An account with this email already exists");
        }

        // The client sends name, email, and password only. Role is fixed here.
        User user = userRepository.save(User.builder()
                .fullName(request.getFullName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT)
                .build());

        return new RegisterResponse(user.getFullName(), user.getEmail(), user.getRole());
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.getEmail().trim();
        // Password check. A failure throws BadCredentialsException, which becomes a 401.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));

        User user = userRepository.findByEmail(email).orElseThrow(
                () -> new org.springframework.security.authentication.BadCredentialsException(
                        "Invalid email or password"));

        // Signed token replaces the password on later requests.
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        return new LoginResponse(token, user.getFullName(), user.getRole());
    }
}
