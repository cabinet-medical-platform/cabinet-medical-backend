package com.cabinet.backend.controller;

import com.cabinet.backend.dto.NotificationDTO;
import com.cabinet.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // liste des notifications
    @GetMapping
    public List<NotificationDTO> getNotifications() {
        return notificationService.getAll();
    }

    // marquer comme lue
    @PostMapping("/{id}/read")
    public void markAsRead(@PathVariable UUID id) {
        notificationService.markAsRead(id);
    }
}
