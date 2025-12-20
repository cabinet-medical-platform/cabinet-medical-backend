package com.cabinet.backend.service;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.RendezVous;

import java.util.UUID;

public interface RendezVousService {

    RendezVous createPatientAndRdv(CreateRendezVousRequest request);

    void patientArrive(UUID rdvId);

    void startConsultation(UUID rdvId);



    void endConsultation(UUID rdvId);


    RendezVous update(UUID rdvId, UpdateRendezVousRequest request);

    void delete(UUID rdvId);
}
