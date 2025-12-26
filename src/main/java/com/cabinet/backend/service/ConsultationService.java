package com.cabinet.backend.service;

import com.cabinet.backend.dto.ConsultationCreateDTO;
import com.cabinet.backend.entity.Consultation;

import java.util.List;
import java.util.UUID;

public interface ConsultationService {
    Consultation createConsultation(ConsultationCreateDTO dto, UUID medecinId, UUID patientId);
    List<Consultation> getConsultationsByMedecin(UUID medecinId);
}
