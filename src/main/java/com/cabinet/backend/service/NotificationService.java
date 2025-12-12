package com.cabinet.backend.service;

import com.cabinet.backend.dto.NotificationDTO;

import java.util.List;

public interface NotificationService {
    List<NotificationDTO> getNotificationsMedecin();
}
