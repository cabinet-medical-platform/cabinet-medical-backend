package com.cabinet.backend.service;

public interface PasswordResetService {

    void generateAndSendOtp(String email);

    void resetPassword(String email, String otp, String newPassword);
}

