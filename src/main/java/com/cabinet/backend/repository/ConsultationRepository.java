package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;
import java.util.UUID;

public interface ConsultationRepository extends JpaRepository<Consultation, UUID> {
    long countByMedecinIdAndDateConsultation(UUID medecinId, Date dateConsultation);
    List<Consultation> findByMedecinIdAndDateConsultation(UUID medecinId, Date dateConsultation);
}
