package com.cabinet.backend.service.Admin;

import com.cabinet.backend.dto.Admin.*;
import com.cabinet.backend.service.Admin.AdminAbonnementService;

import java.util.List;
import java.util.UUID;

public interface AdminMedecinService {

    List<AdminMedecinDto> getAllMedecins();

    void createMedecin(AdminCreateMedecinDto dto);

    void updateMedecin(UUID id, AdminUpdateMedecinDto dto);

    void deleteMedecin(UUID id);

    List<AdminCabinetSimpleDto> getCabinetsDisponibles();
}
