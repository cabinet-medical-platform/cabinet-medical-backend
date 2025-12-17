package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecretaireDetailDto {
    private String id;
    private String nom;
    private String prenom;
    private String cabinetNom;
    private String email;
    private String telephone;
    private Boolean actif;
}