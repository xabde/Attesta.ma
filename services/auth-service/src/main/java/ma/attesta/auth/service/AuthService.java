package ma.attesta.auth.service;

import ma.attesta.auth.dto.AuthResponse;
import ma.attesta.auth.dto.LoginRequest;
import ma.attesta.auth.dto.RegisterRequest;
import ma.attesta.auth.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getUserById(Long id);
}