package com.cabinet.backend.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RendezVousStatsDTO {

    private long aujourdHui;
    private long cetteSemaine;
    private long enAttente;
    private long annules;
}
