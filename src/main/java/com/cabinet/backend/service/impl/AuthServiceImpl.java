package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.LoginRequest;
import com.cabinet.backend.dto.LoginResponse;
import com.cabinet.backend.entity.Utilisateur;
import com.cabinet.backend.mapper.AuthMapper;
import com.cabinet.backend.repository.UtilisateurRepository;
import com.cabinet.backend.security.JwtService;
import com.cabinet.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {

        Utilisateur user = utilisateurRepository
                .findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }


        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                AuthMapper.toUserResponse(user)
        );
    }
}