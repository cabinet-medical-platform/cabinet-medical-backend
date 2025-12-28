package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.ConsultationCreateDTO;
import com.cabinet.backend.dto.OrdonnanceDTO;
import com.cabinet.backend.entity.*;
import com.cabinet.backend.enums.MotifRendezVous;
import com.cabinet.backend.enums.TypeConsultation;
import com.cabinet.backend.repository.*;
import com.cabinet.backend.service.ConsultationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final DossierMedicalRepository dossierMedicalRepository;
    private final MedecinRepository medecinRepository;
    private final PatientRepository patientRepository;
    private final MedicamentRepository medicamentRepository;
    private final RendezVousRepository rendezVousRepository;

    @Override
    public Consultation createConsultation(ConsultationCreateDTO dto, UUID medecinId, UUID patientId) {
        Medecin medecin = medecinRepository.findById(medecinId)
                .orElseThrow(() -> new RuntimeException("Medecin not found"));

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        DossierMedical dossier = patient.getDossierMedical();
        if (dossier == null) {
            // Create a new DossierMedical if none exists
            dossier = DossierMedical.builder()
                    .patient(patient)
                    .build();
            dossier = dossierMedicalRepository.save(dossier);
            patient.setDossierMedical(dossier);
        }

        // Determine TypeConsultation from RendezVous
        TypeConsultation typeConsultation = dto.getType();
        RendezVous rendezVous = rendezVousRepository.findFirstByPatientIdAndMedecinIdAndDateRV(patientId, medecinId, LocalDate.now())
                .orElse(null);

        if (rendezVous != null) {
            if (rendezVous.getMotif() == MotifRendezVous.CONTROLE) {
                typeConsultation = TypeConsultation.CONTROLE;
            } else {
                typeConsultation = TypeConsultation.CONSULTATION;
            }
        }

        if (typeConsultation == null) {
            typeConsultation = TypeConsultation.CONSULTATION;
        }

        Consultation consultation = Consultation.builder()
                .type(typeConsultation)
                .dateConsultation(java.sql.Date.valueOf(LocalDate.now()))
                .examenClinique(dto.getExamenClinique())
                .examSupplementaire(dto.getExamSupplementaire())
                .diagnostic(dto.getDiagnostic())
                .traitement(dto.getTraitement())
                .observations(dto.getObservations())
                .medecin(medecin)
                .dossierMedical(dossier)
                .build();

        Consultation savedConsultation = consultationRepository.save(consultation);

        // Update DossierMedical if info provided
        boolean dossierUpdated = false;
        if (dto.getAntMedicaux() != null) {
            dossier.setAntMedicaux(dto.getAntMedicaux());
            dossierUpdated = true;
        }
        if (dto.getAntChirug() != null) {
            dossier.setAntChirug(dto.getAntChirug());
            dossierUpdated = true;
        }
        if (dto.getAllergies() != null) {
            dossier.setAllergies(dto.getAllergies());
            dossierUpdated = true;
        }
        if (dto.getHabitudes() != null) {
            dossier.setHabitudes(dto.getHabitudes());
            dossierUpdated = true;
        }
        
        if (dossierUpdated) {
            dossierMedicalRepository.save(dossier);
        }

        // Link RendezVous if exists
        if (rendezVous != null) {
            rendezVous.setConsultation(savedConsultation);
            rendezVousRepository.save(rendezVous);
        }

        if (dto.getOrdonnances() != null) {
            for (OrdonnanceDTO ordDto : dto.getOrdonnances()) {
                List<Medicament> medicaments = new ArrayList<>();
                if (ordDto.getMedicamentIds() != null && !ordDto.getMedicamentIds().isEmpty()) {
                    medicaments = medicamentRepository.findAllById(ordDto.getMedicamentIds());
                }

                Ordonnance ordonnance = Ordonnance.builder()
                        .type(ordDto.getType())
                        .date(LocalDate.now())
                        .contenu(ordDto.getContenu())
                        .consultation(savedConsultation)
                        .medicaments(medicaments)
                        .build();
                ordonnanceRepository.save(ordonnance);
            }
        }

        return savedConsultation;
    }

    @Override
    public List<Consultation> getConsultationsByMedecin(UUID medecinId) {
        return consultationRepository.findByMedecinIdOrderByDateConsultationDesc(medecinId);
    }
}
