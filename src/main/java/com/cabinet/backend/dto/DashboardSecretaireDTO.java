package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSecretaireDTO {

    private long totalRdvAujourdhui;
    private long patientsEnAttente;
    private long patientsEnConsultation;

    private List<RendezVousDashboardDTO> rendezVousDuJour;
    private List<RendezVousDashboardDTO> salleAttente;
    private List<RendezVousDashboardDTO> patientEnConsultation;
}
