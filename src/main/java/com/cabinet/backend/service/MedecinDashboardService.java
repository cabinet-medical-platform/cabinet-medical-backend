package com.cabinet.backend.service;

import com.cabinet.backend.dto.*;

import java.util.List;

public interface MedecinDashboardService {
    MedecinStatsDTO getStats();
    List<RendezVousDTO> getRendezVousToday();
    List<RendezVousDTO> getRendezVousByDate(java.time.LocalDate date);
    List<NotificationDTO> getNotifications();
    List<NotificationDTO> getNotificationsByMedecin(java.util.UUID medecinId);
    NotificationDTO markNotificationLu(java.util.UUID notificationId);
    ConsultationStartDTO examinerNotification(java.util.UUID notificationId);
    List<PatientDTO> getPatients();
    List<PatientDTO> searchPatients(String query);
    ActiviteMoisDTO getActiviteMois();
    MedecinProfileDTO getProfile(java.util.UUID medecinId);
}
