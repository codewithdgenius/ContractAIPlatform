package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.User;
import java.util.Optional;
import java.util.List;

/**
 * Enhanced Service interface for User authentication
 */
public interface AuthenticationService {
    User registerUser(String firstName, String lastName, String email, String password, String phoneNumber, String roleName);
    Optional<User> loginUser(String email, String password);
    Boolean validatePassword(String rawPassword, String hashedPassword);
    String hashPassword(String password);
    Optional<User> refreshUserToken(Long userId);
    Boolean resetPassword(String email, String newPassword);
    void logoutUser(Long userId);
}

