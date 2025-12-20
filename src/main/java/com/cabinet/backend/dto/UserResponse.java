package com.cabinet.backend.dto;

import com.cabinet.backend.enums.RoleUtilisateur;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String nom,
        String prenom,
        String email,
        RoleUtilisateur role
) {}

