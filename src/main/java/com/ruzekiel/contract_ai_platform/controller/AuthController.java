package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.config.JwtUtil;
import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.UserLoginDTO;
import com.ruzekiel.contract_ai_platform.dto.UserRegistrationDTO;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.service.AuthenticationService;
import com.ruzekiel.contract_ai_platform.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@Valid @RequestBody UserRegistrationDTO dto) {
        User user = authenticationService.registerUser(
                dto.getFirstName(), dto.getLastName(), dto.getEmail(),
                dto.getPassword(), dto.getPhoneNumber(), dto.getRoleName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(user, "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(@Valid @RequestBody UserLoginDTO dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));
        User user = userService.getUserByEmail(dto.getEmail())
                .orElseThrow(() -> new com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException("User not found"));
        String token = jwtUtil.generateToken(dto.getEmail(), user.getRole().getRoleName());
        return ResponseEntity.ok(ApiResponse.success(Map.of("token", token), "Login successful"));
    }
}
