package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.exception.BusinessException;
import org.springframework.http.HttpStatus;
import com.soundspring.soundspring.dto.RegistrationRequest;
import com.soundspring.soundspring.entity.User;
import com.soundspring.soundspring.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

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
            throw new BusinessException(HttpStatus.BAD_REQUEST, "user.colon");
        }

        if (username.equalsIgnoreCase("maintainer")
                || email.equalsIgnoreCase("maintainer@soundspring.local")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "user.reserved");
        }

        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "user.passwordBytes");
        }

        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(HttpStatus.CONFLICT, "user.usernameTaken");
        }

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(HttpStatus.CONFLICT, "user.emailTaken");
        }

        User user = new User(
                username,
                email,
                passwordEncoder.encode(request.getPassword())
        );

        var saved = userRepository.save(user);
        AuditLog.committed(log, "User created id={}", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public Long getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new BusinessException(HttpStatus.NOT_FOUND, "user.missing"))
                .getId();
    }
}
