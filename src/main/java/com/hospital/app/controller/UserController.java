
package com.hospital.app.controller;

import com.hospital.app.dto.request.RegisterRequest;
import com.hospital.app.dto.request.LoginRequest;
import com.hospital.app.dto.response.LoginResponse;
import com.hospital.app.entity.User;
import com.hospital.app.service.UserService;
import com.hospital.app.security.JwtService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        try {
            User savedUser = userService.registerUser(request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Registration successful");
            response.put("id", savedUser.getId());
            response.put("fullName", savedUser.getFullName());
            response.put("email", savedUser.getEmail());
            response.put("role", savedUser.getRole());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(
            @Valid @RequestBody LoginRequest request) {

        try {
            User user = userService.authenticateUser(
                    request.getEmail(),
                    request.getPassword()
            );

            String token = jwtService.generateToken(
                    user.getEmail(),
                    user.getId(),
                    user.getRole().name()
            );

            LoginResponse response = new LoginResponse(
                    token,
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole().name()
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
