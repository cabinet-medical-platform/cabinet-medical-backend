package com.cabinet.backend.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
public class ConsultationDTO {
    private String idConsultation;
    private String nomPatient;
    private String prenomPatient;

    public ConsultationDTO(String idConsultation, String nomPatient, String prenomPatient) {
        this.idConsultation = idConsultation;
        this.nomPatient = nomPatient;
        this.prenomPatient = prenomPatient;
    }

}

