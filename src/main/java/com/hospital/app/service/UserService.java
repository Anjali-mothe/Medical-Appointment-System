
package com.hospital.app.service;

import com.hospital.app.dto.request.RegisterRequest;
import com.hospital.app.entity.User;
import com.hospital.app.enums.Role;
import com.hospital.app.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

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

    public User registerUser(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(Role.PATIENT);

        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

public User authenticateUser(String email, String password) {

    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

    User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() ->
                    new IllegalArgumentException("Invalid email or password"));

    if (!user.isEnabled()) {
        throw new IllegalArgumentException("Account is disabled");
    }

    if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new IllegalArgumentException("Invalid email or password");
    }

    return user;
}

}
