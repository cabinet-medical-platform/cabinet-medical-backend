package com.cabinet.backend.dto.Admin;

import lombok.Data;

@Data
public class AdminUpdateMedecinDto {

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String specialite;

    // modifiable si besoin
    private String numeroLicence;
}
