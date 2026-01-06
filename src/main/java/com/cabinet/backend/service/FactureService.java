package com.cabinet.backend.service;

import com.cabinet.backend.dto.FactureDTO;
import com.cabinet.backend.entity.Facture;

import java.util.List;
import java.util.UUID;

public interface FactureService {
    FactureDTO createFacture(FactureDTO factureDTO); // هنا غيرنا Facture → FactureDTO
    List<FactureDTO> getAllFactures(); // إذا بغيت ترجع معلومات المريض، يمكن ترجع DTOFactureDTO getFactureById(UUID idFacture);
    FactureDTO getFactureById(UUID idFacture);
    List<FactureDTO> getFacturesByPatientCIN(String cin);
}
