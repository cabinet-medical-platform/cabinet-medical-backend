package com.cabinet.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotNull;
import com.cabinet.backend.enums.TypeConsultation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "consultations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consultation {

    @Id
    @GeneratedValue
    private UUID idConsultation;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TypeConsultation type;

    @Temporal(TemporalType.DATE)
    private Date dateConsultation;

    @Column(columnDefinition = "TEXT")
    private String examenClinique;

    private String examSupplementaire;

    private String diagnostic;

    private String traitement;

    private String observations;

    

    @ManyToOne
    @JoinColumn(name = "medecin_id")
    private Medecin medecin;

    @OneToOne(mappedBy = "consultation")
    private RendezVous rendezVous;

    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ordonnance> ordonnances;

    @OneToOne(mappedBy = "consultation")
    private Facture facture;

    @ManyToOne
    @JoinColumn(name = "dossier_medical_id")
    private DossierMedical dossierMedical;

    public DossierMedical getDossierMedical() { return dossierMedical; }
    public java.util.Date getDateConsultation() { return dateConsultation; }
    public String getDiagnostic() { return diagnostic; }
    public com.cabinet.backend.enums.TypeConsultation getType() { return type; }
}
