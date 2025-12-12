package com.cabinet.backend.repository;

import com.cabinet.backend.entity.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RendezVousRepository extends JpaRepository<RendezVous, UUID> {
    List<RendezVous> findByMedecinIdAndDateRVOrderByHeureRdvAsc(UUID medecinId, LocalDate dateRV);
}
