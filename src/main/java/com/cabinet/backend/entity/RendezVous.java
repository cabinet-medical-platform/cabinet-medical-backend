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
    @Column(name = "id_rendez_vous")
    private UUID idRendezVous;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "motif")
    private MotifRendezVous motif;

    @Column(name = "daterv")

    private LocalDate dateRV;

    @Column(name = "heure_rdv")
    private LocalTime heureRdv;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutRdv statut;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cabinet_id")
    private Cabinet cabinet;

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
}
