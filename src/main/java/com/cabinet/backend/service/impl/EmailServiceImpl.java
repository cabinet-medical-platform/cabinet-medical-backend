package com.cabinet.backend.service.impl;

import com.cabinet.backend.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendOtpEmail(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Réinitialisation du mot de passe - OTP");
        message.setText(
                "Bonjour,\n\n" +
                        "Votre code OTP est : " + otp + "\n" +
                        "Ce code est valide pendant 5 minutes.\n\n" +
                        "Si vous n'avez pas demandé cette action, ignorez cet email."
        );

        mailSender.send(message);
    }
}

