package com.cabinet.backend.dto.Admin;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminMedecinMiniDto {

    private UUID id;
    private String nom;
    private String prenom;
}
