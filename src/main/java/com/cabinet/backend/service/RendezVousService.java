package com.cabinet.backend.service;

import com.cabinet.backend.dto.RendezVousDTO;
import com.cabinet.backend.dto.RendezVousStatsDTO;
import com.cabinet.backend.enums.StatutRdv;

import java.time.LocalDate;
import java.util.List;

public interface RendezVousService {
    List<RendezVousDTO> getHistoriqueRendezVous(LocalDate start, LocalDate end, StatutRdv statut);
    RendezVousStatsDTO getRendezVousStats();
}
