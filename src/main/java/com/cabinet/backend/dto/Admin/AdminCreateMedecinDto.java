package com.cabinet.backend.dto.Admin;

import lombok.Data;
import java.util.UUID;

@Data
public class AdminCreateMedecinDto {

    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String specialite;

    // ✅ OBLIGATOIRE
    private String numeroLicence;

    private String password;

    // cabinet sans médecin
    private UUID cabinetId;
}
