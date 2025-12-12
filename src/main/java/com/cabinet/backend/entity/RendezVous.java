package com.cabinet.backend.entity;

import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.enums.MotifRendezVous;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "rendez_vous")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVous {

    @Id
    @GeneratedValue
    private UUID idRendezVous;

    @NotNull
    @Enumerated(EnumType.STRING)
    private MotifRendezVous motif;

    private LocalDate dateRV;

    private LocalTime heureRdv;

    @Enumerated(EnumType.STRING)
    private StatutRdv statut;


    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "medecin_id")
    private Medecin medecin;

    @ManyToOne
    @JoinColumn(name = "secretaire_id")
    private Secretaire secretaire;

    @OneToOne
    @JoinColumn(name = "consultation_id", unique = true)
    private Consultation consultation;

    public void changerStatut(StatutRdv nouveau) {
        this.statut = nouveau;
    }

    public java.time.LocalTime getHeureRdv() { return heureRdv; }
    public Patient getPatient() { return patient; }
    public Consultation getConsultation() { return consultation; }
    public StatutRdv getStatut() { return statut; }
    public java.util.UUID getIdRendezVous() { return idRendezVous; }
}
