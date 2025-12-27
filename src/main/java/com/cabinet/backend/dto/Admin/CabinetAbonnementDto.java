package com.cabinet.backend.dto.Admin;

import com.cabinet.backend.enums.EtatAbonnement;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CabinetAbonnementDto {

    private String nom;
    private long joursRestants;

    private EtatAbonnement etat;
}
