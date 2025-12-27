package com.cabinet.backend.repository;

import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface RendezVousGestionRepository
        extends JpaRepository<RendezVous, UUID> {

    /* =========================
       LISTES
       ========================= */

    List<RendezVous> findByCabinet_IdAndDateRVOrderByHeureRdvAsc(
            UUID cabinetId,
            LocalDate dateRV
    );

    List<RendezVous> findByCabinet_IdAndDateRVBetweenOrderByDateRVAscHeureRdvAsc(
            UUID cabinetId,
            LocalDate start,
            LocalDate end
    );

    List<RendezVous> findByCabinet_IdAndStatut(
            UUID cabinetId,
            StatutRdv statut
    );

    /* =========================
       STATS
       ========================= */

    long countByCabinet_IdAndDateRV(
            UUID cabinetId,
            LocalDate dateRV
    );

    long countByCabinet_IdAndDateRVBetween(
            UUID cabinetId,
            LocalDate start,
            LocalDate end
    );

    long countByCabinet_IdAndStatut(
            UUID cabinetId,
            StatutRdv statut
    );

    /* =========================
       VALIDATION METIER
       ========================= */

    boolean existsByCabinet_IdAndDateRVAndHeureRdvAndIdRendezVousNot(
            UUID cabinetId,
            LocalDate dateRV,
            LocalTime heureRdv,
            UUID idRendezVous
    );
}
