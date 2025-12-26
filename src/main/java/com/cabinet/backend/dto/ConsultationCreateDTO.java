package com.cabinet.backend.dto;

import com.cabinet.backend.enums.TypeConsultation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationCreateDTO {
    private TypeConsultation type;
    private String examenClinique;
    private String examSupplementaire;
    private String diagnostic;
    private String traitement;
    private String observations;
    
    // Dossier Medical info
    private String antMedicaux;
    private String antChirug;
    private String allergies;
    private String habitudes;
    
    private List<OrdonnanceDTO> ordonnances;
}
