package com.shree.Service;

import com.shree.DTO.AuthResponse;
import com.shree.DTO.LoginRequest;
import com.shree.DTO.RegisterRequest;
import com.shree.DTO.UserDTO;

public interface AuthService {

    AuthResponse login(LoginRequest request) throws Exception;
    AuthResponse register(UserDTO req) throws Exception;

    boolean validateToken(String token);
}
