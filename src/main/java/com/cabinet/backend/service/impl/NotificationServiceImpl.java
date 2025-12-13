package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.NotificationDTO;
import com.cabinet.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    @Override
    public List<NotificationDTO> getAll() {
        // mock simple (tu peux brancher la DB plus tard)
        return List.of(
                new NotificationDTO(1L, "Anne Moreau", "06 45 67 89 01", "RDV", false),
                new NotificationDTO(2L, "Marc Petit", "06 78 90 12 34", "Résultat", true)
        );
    }

    @Override
    public void markAsRead(Long id) {
        // logique simple pour l’instant
        System.out.println("Notification " + id + " marquée comme lue");
    }
}
