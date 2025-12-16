package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {
    long countByMedecinIdAndDateConsultation(UUID medecinId, LocalDate dateConsultation);
    List<Consultation> findByMedecinIdAndDateConsultation(UUID medecinId, LocalDate dateConsultation);
    long countByMedecinIdAndDateConsultationBetween(UUID medecinId, LocalDate start, LocalDate end);
    List<Consultation> findByMedecinIdOrderByDateConsultationDesc(UUID medecinId);
}
