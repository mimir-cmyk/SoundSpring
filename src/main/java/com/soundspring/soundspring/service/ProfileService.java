package com.soundspring.soundspring.service;

import com.soundspring.soundspring.entity.Role;
import com.soundspring.soundspring.entity.User;
import com.soundspring.soundspring.exception.ResourceNotFoundException;
import com.soundspring.soundspring.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public record ProfileResponse(Long id, String username, String email, Role role) {}

    public static ProfileResponse toResponse(User user) {
        return new ProfileResponse(
                user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String username) {
        return toResponse(findUser(username));
    }

    @Transactional
    public ProfileResponse updateEmail(String username, String email) {
        User user = findUser(username);
        String newEmail = email.trim();

        if (newEmail.equalsIgnoreCase("maintainer@soundspring.local")
                && user.getRole() != Role.MAINTAINER) {
            throw new IllegalArgumentException("Email is reserved");
        }

        userRepository.findByEmail(newEmail)
                .filter(other -> !other.getId().equals(user.getId()))
                .ifPresent(other -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already exists");
                });

        user.setEmail(newEmail);
        return toResponse(userRepository.save(user));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}