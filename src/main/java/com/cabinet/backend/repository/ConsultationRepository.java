package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {
    long countByMedecinIdAndDateConsultation(UUID medecinId, LocalDate dateConsultation);
    List<Consultation> findByMedecinIdAndDateConsultation(UUID medecinId, LocalDate dateConsultation);
    long countByMedecinIdAndDateConsultationBetween(UUID medecinId, LocalDate start, LocalDate end);
    List<Consultation> findByMedecinIdOrderByDateConsultationDesc(UUID medecinId);

    List<Consultation> findByDossierMedical_IdDossierOrderByDateConsultationDesc(UUID dossierId);

    @Query("SELECT c.diagnostic, COUNT(c) FROM Consultation c " +
           "WHERE c.dossierMedical.patient.cabinet.id = :cabinetId " +
           "AND c.diagnostic IS NOT NULL GROUP BY c.diagnostic ORDER BY COUNT(c) DESC")
    List<Object[]> topPathologies(@Param("cabinetId") UUID cabinetId);
}
