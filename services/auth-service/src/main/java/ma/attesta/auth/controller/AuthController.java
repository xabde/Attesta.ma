package ma.attesta.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import ma.attesta.auth.dto.AuthResponse;
import ma.attesta.auth.dto.LoginRequest;
import ma.attesta.auth.dto.RegisterRequest;
import ma.attesta.auth.dto.UserResponse;

import ma.attesta.auth.entity.User;
import ma.attesta.auth.exception.UserNotFoundException;
import ma.attesta.auth.repository.UserRepository;
import ma.attesta.auth.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication) {

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        return ResponseEntity.ok(
                authService.getUserById(user.getId())
        );
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                authService.getUserById(id)
        );
    }
}