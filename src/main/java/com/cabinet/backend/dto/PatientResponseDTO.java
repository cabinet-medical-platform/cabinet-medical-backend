package com.cabinet.backend.dto;

import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.Comparator;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientResponseDTO {

    /* ===============================
       IDENTITÉ
       =============================== */
    private UUID id;
    private String nom;
    private String prenom;
    private String cin;

    /* ===============================
       INFOS PERSONNELLES
       =============================== */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNaissance;
    private Integer age;

    private String sexe;
    private String typeMutuelle;
    private String tel;

    /* ===============================
       DASHBOARD (CALCULÉ)
       =============================== */
    private Long nbConsultations;
    private LocalDate derniereVisite;
    private StatutRdv statut;

    /* ===============================
       MAPPING ENTITY → DTO
       =============================== */
    public static PatientResponseDTO fromEntity(Patient patient) {

        // 🔹 Age
        Integer age = null;
        if (patient.getDateNaissance() != null) {
            age = Period.between(
                    patient.getDateNaissance(),
                    LocalDate.now()
            ).getYears();
        }

        // 🔹 RDV list
        var rdvs = patient.getRendezVous();

        // 🔹 Nombre de consultations REALISEES
        long nbConsultations = rdvs == null ? 0 :
                rdvs.stream()
                        .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                        .count();

        // 🔹 Dernière visite
        LocalDate derniereVisite = rdvs == null ? null :
                rdvs.stream()
                        .filter(r -> r.getStatut() == StatutRdv.REALISEE)
                        .max(Comparator.comparing(RendezVous::getDateRV))
                        .map(RendezVous::getDateRV)
                        .orElse(null);

        // 🔹 Statut patient


        return PatientResponseDTO.builder()
                .id(patient.getId())
                .nom(patient.getNom())
                .prenom(patient.getPrenom())
                .cin(patient.getCin())
                .dateNaissance(patient.getDateNaissance())
                .age(age)
                .sexe(patient.getSexe())
                .tel(patient.getTel())
                .typeMutuelle(patient.getTypeMutuelle())
                .nbConsultations(nbConsultations)
                .derniereVisite(derniereVisite)
                .build();
    }
}
