package com.soundspring.soundspring.service;

import com.soundspring.soundspring.dto.RegistrationRequest;
import com.soundspring.soundspring.entity.User;
import com.soundspring.soundspring.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegistrationRequest request) {

        String username = request.getUsername().trim();
        String email = request.getEmail().trim();

        if (username.contains(":")) {
            throw new IllegalArgumentException("Username cannot contain a colon");
        }

        if (username.equalsIgnoreCase("maintainer")
                || email.equalsIgnoreCase("maintainer@soundspring.local")) {
            throw new IllegalArgumentException("Username or email is reserved");
        }

        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Password must be at most 72 UTF-8 bytes");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email already exists");
        }

        User user = new User(
                username,
                email,
                passwordEncoder.encode(request.getPassword())
        );

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Long getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"))
                .getId();
    }
}