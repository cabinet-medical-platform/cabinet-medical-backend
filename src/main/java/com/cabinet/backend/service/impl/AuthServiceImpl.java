package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.LoginRequest;
import com.cabinet.backend.dto.LoginResponse;
import com.cabinet.backend.entity.Utilisateur;
import com.cabinet.backend.exception.CabinetInactiveException;
import com.cabinet.backend.mapper.AuthMapper;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.SecretaireRepository;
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
    private final MedecinRepository medecinRepository;
    private final SecretaireRepository secretaireRepository;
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

        // 🔒 Vérification du statut du cabinet
        checkCabinetStatus(user);


        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                AuthMapper.toUserResponse(user)
        );
    }

    private void checkCabinetStatus(Utilisateur user) {
        switch (user.getRole()) {
            case MEDECIN -> {
                medecinRepository.findById(user.getId()).ifPresent(medecin -> {
                    if (medecin.getCabinet() != null && Boolean.FALSE.equals(medecin.getCabinet().getActif())) {
                        throw new CabinetInactiveException("Votre cabinet est désactivé. Veuillez contacter l'administrateur.");
                    }
                });
            }
            case SECRETAIRE -> {
                secretaireRepository.findById(user.getId()).ifPresent(secretaire -> {
                    if (secretaire.getCabinet() != null && Boolean.FALSE.equals(secretaire.getCabinet().getActif())) {
                        throw new CabinetInactiveException("Votre cabinet est désactivé. Veuillez contacter l'administrateur.");
                    }
                });
            }
        }
    }
}