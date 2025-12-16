package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.RendezVousDTO;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.TypeConsultation;
import org.springframework.stereotype.Component;

@Component
public class RendezVousMapper {

    public RendezVousDTO toDto(RendezVous rv) {
        String heure = rv.getHeureRdv() != null ? rv.getHeureRdv().toString() : "";
        String nomPatient = rv.getPatient() != null ? rv.getPatient().getNom() + " " + rv.getPatient().getPrenom() : "";
        String cin = rv.getPatient() != null ? rv.getPatient().getCin() : "";
        String type = rv.getConsultation() != null && rv.getConsultation().getType() != null ? rv.getConsultation().getType().name() : TypeConsultation.CONSULTATION.name();
        String statut = rv.getStatut() != null ? rv.getStatut().name() : "";
        boolean urgent = isUrgent(rv);
        return RendezVousDTO.builder()
                .id(rv.getIdRendezVous())
                .heure(heure)
                .nomPatient(nomPatient)
                .cin(cin)
                .type(type)
                .statut(statut)
                .urgent(urgent)
                .build();
    }

    private boolean isUrgent(RendezVous rv) {
        if (rv.getHeureRdv() == null) return false;
        java.time.LocalTime now = java.time.LocalTime.now();
        return rv.getHeureRdv().isBefore(now.plusMinutes(30));
    }
}
