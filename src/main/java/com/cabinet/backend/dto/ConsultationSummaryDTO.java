package com.cabinet.backend.dto;

import com.cabinet.backend.enums.TypeConsultation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationSummaryDTO {
    private UUID idConsultation;
    private TypeConsultation type;
    private LocalDate dateConsultation;
    private String diagnostic;
    private String traitement;
}
