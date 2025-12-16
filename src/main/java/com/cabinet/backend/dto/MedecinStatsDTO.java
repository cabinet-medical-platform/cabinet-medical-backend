package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedecinStatsDTO {
    private long consultationsAujourdhui;
    private long terminees;
    private long patientsEnAttente;
    private long urgents;
    private long ordinancesEmises;
    private BigDecimal loyerCabinet;
    private String loyerEcheance;

}
