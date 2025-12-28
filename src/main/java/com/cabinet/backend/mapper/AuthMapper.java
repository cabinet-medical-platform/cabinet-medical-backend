package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.UserResponse;
import com.cabinet.backend.entity.Utilisateur;

public class AuthMapper {

    public static UserResponse toUserResponse(Utilisateur user) {
        return new UserResponse(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getRole()
        );
    }
}
