package com.cabinet.backend.dto;

import com.cabinet.backend.enums.MotifRendezVous;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class RendezVousDashboardDTO {

    private UUID id;
    private LocalDate dateRV;
    private LocalTime heureRdv;
    private MotifRendezVous motif;
    private String nomPatient;
    private String prenomPatient;
    private String cin;

    // ✅ CONSTRUCTEUR OBLIGATOIRE POUR JPQL
    public RendezVousDashboardDTO(
            UUID id,
            LocalDate dateRV,
            LocalTime heureRdv,
            MotifRendezVous motif,
            String nomPatient,
            String prenomPatient,
            String cin
    ) {
        this.id = id;
        this.dateRV = dateRV;
        this.heureRdv = heureRdv;
        this.motif = motif;
        this.nomPatient = nomPatient;
        this.prenomPatient = prenomPatient;
        this.cin = cin;
    }

    // Getters (obligatoires pour Jackson)
    public UUID getId() {
        return id;
    }

    public LocalDate getDateRV() {
        return dateRV;
    }

    public LocalTime getHeureRdv() {
        return heureRdv;
    }

    public MotifRendezVous getMotif() {
        return motif;
    }

    public String getNomPatient() {
        return nomPatient;
    }

    public String getPrenomPatient() {
        return prenomPatient;
    }

    public String getCin() {
        return cin;
    }
}
