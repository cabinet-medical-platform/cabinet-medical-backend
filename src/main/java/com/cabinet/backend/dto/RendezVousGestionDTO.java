package com.cabinet.backend.dto;

import com.cabinet.backend.enums.StatutRdv;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
public class RendezVousGestionDTO {

    private UUID id;

    private LocalDate date;
    private LocalTime heure;

    private String patientNom;
    private String patientCin;

    private String medecinNom;
    private String secretaireNom;

    private String motif;
    private StatutRdv statut;
}
