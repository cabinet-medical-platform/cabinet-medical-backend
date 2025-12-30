package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.LoginRequest;
import com.cabinet.backend.dto.LoginResponse;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.entity.Utilisateur;
import com.cabinet.backend.enums.RoleUtilisateur;
import com.cabinet.backend.exception.CabinetInactiveException;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.SecretaireRepository;
import com.cabinet.backend.repository.UtilisateurRepository;
import com.cabinet.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.UUID;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private MedecinRepository medecinRepository;

    @Mock
    private SecretaireRepository secretaireRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    //  TEST LOGIN SUCCESS
    @Test
    void login_success() {
        // GIVEN
        LoginRequest request = new LoginRequest("test@gmail.com", "1234");

        Utilisateur user = new Utilisateur();
        user.setId(UUID.randomUUID());
        user.setEmail("test@gmail.com");
        user.setPassword("hashedPassword");
        user.setRole(RoleUtilisateur.ADMIN); // باش نتفاداو checkCabinetStatus

        Mockito.when(utilisateurRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        Mockito.when(passwordEncoder.matches("1234", "hashedPassword"))
                .thenReturn(true);

        Mockito.when(jwtService.generateToken(user))
                .thenReturn("fake-jwt-token");

        // WHEN
        LoginResponse response = authService.login(request);

        // THEN
        assertNotNull(response);
        assertEquals("fake-jwt-token", response.token());
        assertNotNull(response.user());
    }

    //  TEST LOGIN EMAIL INCORRECT
    @Test
    void login_invalid_email() {
        LoginRequest request = new LoginRequest("wrong@gmail.com", "1234");

        Mockito.when(utilisateurRepository.findByEmail("wrong@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }

    //  TEST LOGIN PASSWORD INCORRECT
    @Test
    void login_invalid_password() {
        LoginRequest request = new LoginRequest("test@gmail.com", "wrong");

        Utilisateur user = new Utilisateur();
        user.setEmail("test@gmail.com");
        user.setPassword("hashedPassword");
        user.setRole(RoleUtilisateur.ADMIN);

        Mockito.when(utilisateurRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        Mockito.when(passwordEncoder.matches("wrong", "hashedPassword"))
                .thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }
    @Test
    void login_medecin_cabinet_inactive() {
        // GIVEN
        LoginRequest request = new LoginRequest("med@gmail.com", "1234");

        Utilisateur user = new Utilisateur();
        user.setId(UUID.randomUUID());
        user.setEmail("med@gmail.com");
        user.setPassword("hashedPassword");
        user.setRole(RoleUtilisateur.MEDECIN);

        Cabinet cabinet = new Cabinet();
        cabinet.setActif(false); //  cabinet désactivé

        Medecin medecin = new Medecin();
        medecin.setId(user.getId());
        medecin.setCabinet(cabinet);

        Mockito.when(utilisateurRepository.findByEmail("med@gmail.com"))
                .thenReturn(Optional.of(user));

        Mockito.when(passwordEncoder.matches("1234", "hashedPassword"))
                .thenReturn(true);

        Mockito.when(medecinRepository.findById(user.getId()))
                .thenReturn(Optional.of(medecin));

        // WHEN + THEN
        assertThrows(CabinetInactiveException.class, () -> {
            authService.login(request);
        });
    }

}
