package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.User;
import java.util.Optional;
import java.util.List;

/**
 * Service interface for User management
 */
public interface UserService {
    User createUser(User user);
    Optional<User> getUserById(Long id);
    Optional<User> getUserByEmail(String email);
    List<User> getAllUsers();
    User updateUser(User user);
    void deleteUser(Long id);
    Boolean userExists(String email);
}

