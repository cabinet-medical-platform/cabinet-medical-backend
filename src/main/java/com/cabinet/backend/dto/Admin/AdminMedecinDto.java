package com.cabinet.backend.dto.Admin;

import lombok.Data;
import java.util.UUID;

@Data
public class AdminMedecinDto {

    private UUID id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String specialite;

    // ✅ AJOUT OBLIGATOIRE
    private String numeroLicence;

    private Cabinet cabinet;

    @Data
    public static class Cabinet {
        private UUID id;
        private String nom;
        private Boolean actif;
    }
}
