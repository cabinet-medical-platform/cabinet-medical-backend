package com.cabinet.backend.service.impl;

import com.cabinet.backend.entity.PasswordResetToken;
import com.cabinet.backend.entity.Utilisateur;
import com.cabinet.backend.repository.PasswordResetTokenRepository;
import com.cabinet.backend.repository.UtilisateurRepository;
import com.cabinet.backend.service.PasswordResetService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.cabinet.backend.service.EmailService;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepo;
    private final UtilisateurRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final int OTP_EXPIRATION_MINUTES = 5;

    @Override
    public void generateAndSendOtp(String email) {

        Utilisateur user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));

        tokenRepo.deleteByEmail(email);

        String otp = String.valueOf(
                100000 + new Random().nextInt(900000)
        );

        PasswordResetToken token = PasswordResetToken.builder()
                .email(email)
                .otp(otp)
                .expirationDate(
                        LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES)
                )
                .used(false)
                .build();

        tokenRepo.save(token);

        emailService.sendOtpEmail(email, otp);
    }

    @Override
    public void resetPassword(String email, String otp, String newPassword) {

        PasswordResetToken token = tokenRepo
                .findByEmailAndOtpAndUsedFalse(email, otp)
                .orElseThrow(() ->
                        new RuntimeException("OTP invalide"));

        if (token.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expiré");
        }

        Utilisateur user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        token.setUsed(true);
        tokenRepo.save(token);
    }
}

