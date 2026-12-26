package com.operekuta.nbd.auth.service;

import com.operekuta.nbd.auth.exception.DuplicateUsernameException;
import com.operekuta.nbd.entity.User;
import com.operekuta.nbd.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String username, String rawPassword) {
        String normalizedUsername = username.trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateUsernameException(normalizedUsername);
        }

        return userRepository.save(new User(
                normalizedUsername,
                passwordEncoder.encode(rawPassword)
        ));
    }
}
