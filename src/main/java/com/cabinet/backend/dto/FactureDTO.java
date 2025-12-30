package com.cabinet.backend.dto;

import com.cabinet.backend.enums.ModePaiement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FactureDTO {
    private BigDecimal montant;
    private ModePaiement modePaiement;
    private UUID consultationId;

    // pour frontend
    private String nomPatient;
    private String prenomPatient;
    private String cinPatient;
}

