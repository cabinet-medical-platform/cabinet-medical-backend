package com.cabinet.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "documents_medicaux")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentMedical {

    @Id
    @GeneratedValue
    private UUID idDocument;

    @ManyToOne
    @JoinColumn(name = "dossier_medical_id")
    private DossierMedical dossierMedical;
}
