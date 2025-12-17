package com.cabinet.backend.controller;

import com.cabinet.backend.dto.ForgetPasswordRequest;
import com.cabinet.backend.dto.LoginRequest;
import com.cabinet.backend.dto.LoginResponse;
import com.cabinet.backend.dto.ResetPasswordRequest;
import com.cabinet.backend.service.AuthService;
import com.cabinet.backend.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin("*")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    //login
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
    //forget-password
    @PostMapping("/forget-password")
    public void forgetPassword(@RequestBody ForgetPasswordRequest request) {
        passwordResetService.generateAndSendOtp(request.getEmail());
    }

    @PostMapping("/reset-password")
    public void resetPassword(@RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(
                request.getEmail(),
                request.getOtp(),
                request.getNewPassword()
        );
    }

}

