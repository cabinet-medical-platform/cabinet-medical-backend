package com.cabinet.backend.service;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousDashboardDTO;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.RendezVous;

import java.util.List;
import java.util.UUID;

public interface RendezVousService {

    RendezVous create(CreateRendezVousRequest request);

    List<RendezVousDashboardDTO> getDashboard();

    RendezVous update(UUID id, UpdateRendezVousRequest request);

    void delete(UUID id);
}
