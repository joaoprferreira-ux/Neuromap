package com.neuromap.service;

import com.neuromap.model.AppUser;
import com.neuromap.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser register(String username, String email, String rawPassword) {
        if (userRepository.existsByUsername(username)) throw new IllegalArgumentException("Username ja existe.");
        if (userRepository.existsByEmail(email)) throw new IllegalArgumentException("Email ja existe.");
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole("ROLE_USER");
        return userRepository.save(user);
    }
}