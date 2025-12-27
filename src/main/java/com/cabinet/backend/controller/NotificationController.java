package com.cabinet.backend.controller;

import com.cabinet.backend.dto.NotificationDTO;
import com.cabinet.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public void markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }
}
