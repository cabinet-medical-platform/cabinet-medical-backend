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

    public long getConsultationsAujourdhui() { return consultationsAujourdhui; }
    public void setConsultationsAujourdhui(long consultationsAujourdhui) { this.consultationsAujourdhui = consultationsAujourdhui; }
    public long getTerminees() { return terminees; }
    public void setTerminees(long terminees) { this.terminees = terminees; }
    public long getPatientsEnAttente() { return patientsEnAttente; }
    public void setPatientsEnAttente(long patientsEnAttente) { this.patientsEnAttente = patientsEnAttente; }
    public long getUrgents() { return urgents; }
    public void setUrgents(long urgents) { this.urgents = urgents; }
    public long getOrdinancesEmises() { return ordinancesEmises; }
    public void setOrdinancesEmises(long ordinancesEmises) { this.ordinancesEmises = ordinancesEmises; }
    public BigDecimal getLoyerCabinet() { return loyerCabinet; }
    public void setLoyerCabinet(BigDecimal loyerCabinet) { this.loyerCabinet = loyerCabinet; }
    public String getLoyerEcheance() { return loyerEcheance; }
    public void setLoyerEcheance(String loyerEcheance) { this.loyerEcheance = loyerEcheance; }
}
