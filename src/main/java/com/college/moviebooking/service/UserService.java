package com.college.moviebooking.service;

import com.college.moviebooking.model.Role;
import com.college.moviebooking.model.User;
import com.college.moviebooking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger log =
            LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(User user) {
        if (user.getName() == null || user.getName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().length() < 4) {
            log.warn("Registration failed: Invalid user details");
            throw new IllegalArgumentException("Enter name, email and a password of at least 4 characters");
        }
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            log.warn("Registration failed: Email already registered");
            throw new IllegalArgumentException("Email is already registered");
        }
        user.setId(null);
        user.setRole(Role.USER);
        user.setPassword(encoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        log.info("User registered successfully. User ID: {}",
                savedUser.getId());
        return savedUser;
    }

    public User login(String email, String password) {
        log.info("User login initiated");
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Login failed: Invalid email or password");
                    return new IllegalArgumentException(
                            "Invalid email or password");
                });
        if (!encoder.matches(password, user.getPassword())) {
            log.info("Invalid email or password");
            throw new IllegalArgumentException("Invalid email or password");
        }
        log.info("User logged in successfully. User ID: {}, Role: {}, Name: {}",
                user.getId(), user.getRole(), user.getName());
        return user;
    }
}
