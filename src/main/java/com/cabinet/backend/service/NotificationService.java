package com.cabinet.backend.service;

import com.cabinet.backend.dto.NotificationDTO;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    List<NotificationDTO> getAll();
    void markAsRead(UUID id);
}
