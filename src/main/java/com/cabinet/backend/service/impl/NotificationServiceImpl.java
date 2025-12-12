package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.NotificationDTO;
import com.cabinet.backend.entity.Notification;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.repository.NotificationRepository;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final MedecinRepository medecinRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository, MedecinRepository medecinRepository) {
        this.notificationRepository = notificationRepository;
        this.medecinRepository = medecinRepository;
    }

    @Override
    public List<NotificationDTO> getNotificationsMedecin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Medecin medecin = medecinRepository.findAll().stream().filter(m -> username.equals(m.getLogin())).findFirst().orElse(null);
        if (medecin == null) return List.of();
        return notificationRepository.findByMedecinIdOrderByDateNotificationDesc(medecin.getId())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private NotificationDTO toDto(Notification n) {
        String temps = humanize(n.getDateNotification());
        String dateStr = n.getDateNotification().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        NotificationDTO dto = new NotificationDTO();
        dto.setId(n.getId());
        dto.setMessage(n.getMessage());
        dto.setType(n.getType().name());
        dto.setPatientNom(n.getPatientNom());
        dto.setDateNotification(dateStr);
        dto.setTempsEcoule(temps);
        dto.setLue(n.isLue());
        return dto;
    }

    private String humanize(java.time.LocalDateTime ts) {
        Duration d = Duration.between(ts, java.time.LocalDateTime.now());
        long minutes = d.toMinutes();
        if (minutes < 60) return "il y a " + minutes + " min";
        long hours = d.toHours();
        if (hours < 24) return "il y a " + hours + " h";
        long days = d.toDays();
        return "il y a " + days + " j";
    }
}
