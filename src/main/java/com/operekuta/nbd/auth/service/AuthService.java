package com.operekuta.nbd.auth.service;

import com.operekuta.nbd.auth.exception.DuplicateUsernameException;
import com.operekuta.nbd.entity.Role;
import com.operekuta.nbd.entity.User;
import com.operekuta.nbd.repository.RoleRepository;
import com.operekuta.nbd.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String username, String rawPassword) {
        String normalizedUsername = username.trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateUsernameException(normalizedUsername);
        }

        Role userRole = roleRepository.findByName(Role.USER)
                .orElseThrow(() -> new IllegalStateException("Required USER role is not initialized"));

        User user = new User(normalizedUsername, passwordEncoder.encode(rawPassword));
        user.addRole(userRole);
        return userRepository.save(user);
    }
}
