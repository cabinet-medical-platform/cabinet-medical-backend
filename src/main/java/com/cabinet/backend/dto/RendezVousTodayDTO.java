package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousTodayDTO {

    private String heure;              // 09:00
    private String nomCompletPatient;  // Hakim Majda
    private String cin;                // w1456
    private String motif;              // CONSULTATION
    private String statut;             // CONFIRMEE | EN_ATTENTE | EN_CONSULTATION
}
