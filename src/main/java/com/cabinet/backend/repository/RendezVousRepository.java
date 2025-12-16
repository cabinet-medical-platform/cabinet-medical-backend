package com.cabinet.backend.repository;

import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RendezVousRepository extends JpaRepository<RendezVous, UUID> {
    List<RendezVous> findByMedecinIdAndDateRVOrderByHeureRdvAsc(UUID medecinId, LocalDate dateRV);
    long countByMedecinIdAndDateRVBetween(UUID medecinId, LocalDate start, LocalDate end);
    long countByMedecinIdAndStatutAndDateRVBetween(UUID medecinId, StatutRdv statut, LocalDate start, LocalDate end);
}
