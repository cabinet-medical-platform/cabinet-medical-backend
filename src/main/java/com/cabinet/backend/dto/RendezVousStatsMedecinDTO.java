package com.cabinet.backend.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVousStatsMedecinDTO {
    private long totalRdv;
    private long rdvAujourdhui;
    private long rdvAvenir;
    private double tauxRealisation;
}