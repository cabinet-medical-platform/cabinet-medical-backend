package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.NotificationDTO;
import com.cabinet.backend.entity.Notification;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class NotificationMapper {

    public NotificationDTO toDto(Notification n) {
        String created = n.getDateNotification() != null ? n.getDateNotification().format(DateTimeFormatter.ISO_LOCAL_DATE) : "";
        com.cabinet.backend.dto.PatientBriefDTO patient = null;
        if (n.getPatient() != null) {
            patient = com.cabinet.backend.dto.PatientBriefDTO.builder()
                    .id(n.getPatient().getId())
                    .nom(n.getPatient().getNom())
                    .prenom(n.getPatient().getPrenom())
                    .cin(n.getPatient().getCin())
                    .build();
        }
        return NotificationDTO.builder()
                .id(n.getId())
                .type(n.getType() != null ? n.getType().name() : null)
                .statut(n.getStatut() != null ? n.getStatut().name() : null)
                .patient(patient)
                .createdAt(created)
                .build();
    }

    private String humanize(LocalDate ts) { return ""; }
}
