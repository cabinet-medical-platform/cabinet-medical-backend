package com.cabinet.backend.service;

import com.cabinet.backend.dto.LoginRequest;
import com.cabinet.backend.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}

