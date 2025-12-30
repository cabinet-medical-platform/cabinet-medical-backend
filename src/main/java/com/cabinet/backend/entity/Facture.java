package com.cabinet.backend.entity;

import com.cabinet.backend.enums.ModePaiement;
import com.cabinet.backend.enums.StatutFacture;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "factures")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facture {

    @Id
    @GeneratedValue
    private UUID idFacture;

    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private ModePaiement modePaiement;

    private LocalDate dateFacture;

    @OneToOne
    @JoinColumn(name = "consultation_id", unique = true)
    private Consultation consultation;

    @Transient
    public String getNomPatient() {
        return (consultation != null
                && consultation.getDossierMedical() != null
                && consultation.getDossierMedical().getPatient() != null)
                ? consultation.getDossierMedical().getPatient().getNom()
                : "";
    }

    @Transient
    public String getPrenomPatient() {
        return (consultation != null
                && consultation.getDossierMedical() != null
                && consultation.getDossierMedical().getPatient() != null)
                ? consultation.getDossierMedical().getPatient().getPrenom()
                : "";
    }

    @Transient
    public String getCINPatient() {
        return (consultation != null
                && consultation.getDossierMedical() != null
                && consultation.getDossierMedical().getPatient() != null)
                ? consultation.getDossierMedical().getPatient().getCin()
                : "";
    }

}
