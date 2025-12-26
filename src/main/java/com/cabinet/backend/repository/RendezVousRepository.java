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
    java.util.Optional<RendezVous> findFirstByPatientIdAndMedecinIdAndDateRV(UUID patientId, UUID medecinId, LocalDate dateRV);

    @org.springframework.data.jpa.repository.Query("SELECT r FROM RendezVous r WHERE r.medecin.id = :medecinId " +
           "AND (CAST(:start as date) IS NULL OR r.dateRV >= :start) " +
           "AND (CAST(:end as date) IS NULL OR r.dateRV <= :end) " +
           "AND (CAST(:statut as string) IS NULL OR r.statut = :statut) " +
           "ORDER BY r.dateRV DESC, r.heureRdv DESC")
    List<RendezVous> findHistorique(@org.springframework.data.repository.query.Param("medecinId") UUID medecinId,
                                    @org.springframework.data.repository.query.Param("start") LocalDate start,
                                    @org.springframework.data.repository.query.Param("end") LocalDate end,
                                    @org.springframework.data.repository.query.Param("statut") StatutRdv statut);
    long countByMedecinId(UUID medecinId);
    long countByMedecinIdAndDateRV(UUID medecinId, LocalDate date);
    long countByMedecinIdAndStatutInAndDateRVGreaterThanEqual(UUID medecinId, java.util.Collection<StatutRdv> statuts, LocalDate date);
    long countByMedecinIdAndStatut(UUID medecinId, StatutRdv statut);
}