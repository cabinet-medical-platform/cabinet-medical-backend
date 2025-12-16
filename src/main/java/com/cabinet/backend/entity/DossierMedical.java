package com.cabinet.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "dossiers_medicaux")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DossierMedical {

    @Getter
    @Id
    @GeneratedValue
    private UUID idDossier;

    @Column(columnDefinition = "TEXT")
    private String antMedicaux;

    private String antChirug;
    private String allergies;

    private String traitement;

    private String habitudes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDate dateCreation;

    

    @Getter
    @OneToOne
    @JoinColumn(name = "patient_id", unique = true, nullable = false)
    private Patient patient;

    @OneToMany(mappedBy = "dossierMedical", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Consultation> historiqueConsultations;

    @OneToMany(mappedBy = "dossierMedical", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentMedical> documentsMedicaux;

}
