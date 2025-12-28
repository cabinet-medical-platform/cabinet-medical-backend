package com.cabinet.backend.repository;

import com.cabinet.backend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByMedecinIdOrderByDateNotificationDesc(UUID medecinId);
}
