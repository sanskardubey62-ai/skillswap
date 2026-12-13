package com.skillswap.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.skillswap.dto.AuthResponse;
import com.skillswap.dto.LoginRequest;
import com.skillswap.entity.student;
import com.skillswap.repository.StudentRepository;
import com.skillswap.security.JwtUtil;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final StudentRepository studentRepository;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          StudentRepository studentRepository,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.studentRepository = studentRepository;
        this.jwtUtil = jwtUtil;
    }

    // Login API
    // POST http://localhost:8081/api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Email aur Password verify karna (BCrypt automatically check hoga)
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            student foundStudent = studentRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            String token = jwtUtil.generateToken(foundStudent.getEmail(), foundStudent.getRole());

            AuthResponse response = new AuthResponse(
                    token,
                    foundStudent.getId(),
                    foundStudent.getName(),
                    foundStudent.getEmail(),
                    foundStudent.getDepartment(),
                    foundStudent.getRole()
            );

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return new ResponseEntity<>("Invalid email or password", HttpStatus.UNAUTHORIZED);
        }
    }
}