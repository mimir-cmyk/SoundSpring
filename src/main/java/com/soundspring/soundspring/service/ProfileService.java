package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.entity.Role;
import com.soundspring.soundspring.entity.User;
import com.soundspring.soundspring.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    private static final Logger log = LoggerFactory.getLogger(ProfileService.class);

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
            throw new BusinessException(HttpStatus.BAD_REQUEST, "user.emailReserved");
        }

        userRepository.findByEmail(newEmail)
                .filter(other -> !other.getId().equals(user.getId()))
                .ifPresent(other -> {
                    throw new BusinessException(HttpStatus.CONFLICT, "user.emailTaken");
                });

        user.setEmail(newEmail);
        var saved = userRepository.save(user);
        AuditLog.committed(log, "Profile updated userId={}", saved.getId());
        return toResponse(saved);
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "user.missing"));
    }
}
