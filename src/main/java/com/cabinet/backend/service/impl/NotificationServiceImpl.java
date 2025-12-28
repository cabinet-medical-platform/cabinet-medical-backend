package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.NotificationDTO;
import com.cabinet.backend.mapper.NotificationMapper;
import com.cabinet.backend.entity.Notification;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.repository.NotificationRepository;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final MedecinRepository medecinRepository;
    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationRepository notificationRepository, MedecinRepository medecinRepository, NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.medecinRepository = medecinRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    public List<NotificationDTO> getAll() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        Medecin medecin = medecinRepository.findAll().stream()
                .filter(m -> username != null && username.equals(m.getEmail()))
                .findFirst()
                .orElse(null);
        if (medecin == null) return List.of();
        return notificationRepository.findByMedecinIdOrderByDateNotificationDesc(medecin.getId())
                .stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(java.util.UUID id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setLue(true);
            notificationRepository.save(n);
        });
    }
}
