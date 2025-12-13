package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousTodayDTO {

    private String heure;              // 09:00
    private String nomCompletPatient;  // Marie Dubois
    private String cin;                // AB123456
    private String motif;              // Consultation | Contrôle | Urgence
    private String statut;             // Confirmé | En attente | Urgent
}
