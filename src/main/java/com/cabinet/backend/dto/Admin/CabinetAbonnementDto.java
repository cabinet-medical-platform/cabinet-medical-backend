package com.cabinet.backend.dto.Admin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CabinetAbonnementDto {

    private String nom;
    private long joursRestants;
    private String etat; // ACTIF | ALERTE | EXPIRE
}
