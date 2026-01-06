package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.FactureDTO;
import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.entity.Facture;
import com.cabinet.backend.repository.ConsultationRepository;
import com.cabinet.backend.repository.FactureRepository;
import com.cabinet.backend.service.FactureService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class FactureServiceImpl implements FactureService {

    private final FactureRepository factureRepository;
    private final ConsultationRepository consultationRepository;

    public FactureServiceImpl(FactureRepository factureRepository, ConsultationRepository consultationRepository) {
        this.factureRepository = factureRepository;
        this.consultationRepository = consultationRepository;
    }

    @Override
    public FactureDTO createFacture(FactureDTO dto) {
        Consultation consultation = consultationRepository.findById(dto.getConsultationId())
                .orElseThrow(() -> new RuntimeException("Consultation not found"));

        Facture facture = Facture.builder()
                .montant(dto.getMontant())
                .modePaiement(dto.getModePaiement())
                .consultation(consultation)
                .build();

        factureRepository.save(facture);

        // Consultation → DossierMedical → Patient
        FactureDTO response = new FactureDTO();
        response.setMontant(facture.getMontant());
        response.setModePaiement(facture.getModePaiement());
        response.setConsultationId(consultation.getIdConsultation());

        if (consultation.getDossierMedical() != null && consultation.getDossierMedical().getPatient() != null) {
            response.setNomPatient(consultation.getDossierMedical().getPatient().getNom());
            response.setPrenomPatient(consultation.getDossierMedical().getPatient().getPrenom());
            response.setCinPatient(consultation.getDossierMedical().getPatient().getCin());
        }

        return response;
    }
    public List<FactureDTO> getFacturesByPatientCIN(String cin) {
        List<Facture> factures = factureRepository.findByConsultationDossierMedicalPatientCin(cin);

        return factures.stream().map(f -> {
            FactureDTO dto = new FactureDTO();
            dto.setMontant(f.getMontant());
            dto.setModePaiement(f.getModePaiement());
            dto.setConsultationId(f.getConsultation().getIdConsultation());
            if (f.getConsultation().getDossierMedical() != null &&
                    f.getConsultation().getDossierMedical().getPatient() != null) {
                dto.setNomPatient(f.getConsultation().getDossierMedical().getPatient().getNom());
                dto.setPrenomPatient(f.getConsultation().getDossierMedical().getPatient().getPrenom());
                dto.setCinPatient(f.getConsultation().getDossierMedical().getPatient().getCin());
            }
            return dto;
        }).toList();
    }


    @Override
    public List<FactureDTO> getAllFactures() {
        List<Facture> factures = factureRepository.findAll();
        return factures.stream().map(f -> {
            FactureDTO dto = new FactureDTO();
            dto.setMontant(f.getMontant());
            dto.setModePaiement(f.getModePaiement());
            dto.setConsultationId(f.getConsultation().getIdConsultation());
            if (f.getConsultation().getDossierMedical() != null &&
                    f.getConsultation().getDossierMedical().getPatient() != null) {
                dto.setNomPatient(f.getConsultation().getDossierMedical().getPatient().getNom());
                dto.setPrenomPatient(f.getConsultation().getDossierMedical().getPatient().getPrenom());
                dto.setCinPatient(f.getConsultation().getDossierMedical().getPatient().getCin());
            }
            return dto;
        }).toList();
    }


    @Override
    public FactureDTO getFactureById(UUID idFacture) {
        Facture f = factureRepository.findById(idFacture)
                .orElseThrow(() -> new RuntimeException("Facture not found"));

        FactureDTO dto = new FactureDTO();
        dto.setMontant(f.getMontant());
        dto.setModePaiement(f.getModePaiement());
        dto.setConsultationId(f.getConsultation().getIdConsultation());
        if (f.getConsultation().getDossierMedical() != null &&
                f.getConsultation().getDossierMedical().getPatient() != null) {
            dto.setNomPatient(f.getConsultation().getDossierMedical().getPatient().getNom());
            dto.setPrenomPatient(f.getConsultation().getDossierMedical().getPatient().getPrenom());
            dto.setCinPatient(f.getConsultation().getDossierMedical().getPatient().getCin());
        }
        return dto;
    }

}
