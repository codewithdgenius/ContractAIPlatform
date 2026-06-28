package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.entity.Role;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.repository.RoleRepository;
import com.ruzekiel.contract_ai_platform.service.AuthenticationService;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;

/**
 * Service implementation for User authentication
 */
@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User registerUser(String firstName, String lastName, String email, String password, 
                            String phoneNumber, String roleName) {
        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("User already exists with email: " + email);
        }

        // Find role
        Role role = roleRepository.findByRoleName(roleName);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found: " + roleName);
        }

        // Create new user
        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(hashPassword(password))
                .phoneNumber(phoneNumber)
                .role(role)
                .build();

        return userRepository.save(user);
    }

    @Override
    public Optional<User> loginUser(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            if (validatePassword(password, user.get().getPassword())) {
                // Update last login
                User u = user.get();
                u.setLastLoginAt(java.time.LocalDateTime.now());
                userRepository.save(u);
                return user;
            }
        }
        throw new BusinessException("Invalid email or password");
    }

    @Override
    public Boolean validatePassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }

    @Override
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    @Override
    public Optional<User> refreshUserToken(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public Boolean resetPassword(String email, String newPassword) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            User u = user.get();
            u.setPassword(hashPassword(newPassword));
            userRepository.save(u);
            return true;
        }
        return false;
    }

    @Override
    public void logoutUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            // Clear session or token if needed
            // For now, just mark as logged out
        }
    }
}

