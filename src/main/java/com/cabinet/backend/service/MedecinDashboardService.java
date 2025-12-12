package com.cabinet.backend.service;

import com.cabinet.backend.dto.*;

import java.util.List;

public interface MedecinDashboardService {
    MedecinStatsDTO getStats();
    List<RendezVousDTO> getRendezVousToday();
    List<NotificationDTO> getNotifications();
    List<PatientDTO> getPatients();
    List<PatientDTO> searchPatients(String query);
    ActiviteMoisDTO getActiviteMois();
}
