package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.ConsultationCreateDTO;
import com.cabinet.backend.entity.*;
import com.cabinet.backend.enums.TypeConsultation;
import com.cabinet.backend.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceImplTest {

    @Mock
    private ConsultationRepository consultationRepository;
    @Mock
    private OrdonnanceRepository ordonnanceRepository;
    @Mock
    private DossierMedicalRepository dossierMedicalRepository;
    @Mock
    private MedecinRepository medecinRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private MedicamentRepository medicamentRepository;
    @Mock
    private RendezVousRepository rendezVousRepository;

    @InjectMocks
    private ConsultationServiceImpl consultationService;

    @Test
    void testCreateConsultation_success() {
        // GIVEN
        UUID medecinId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();

        Medecin medecin = new Medecin();
        medecin.setId(medecinId);

        Patient patient = new Patient();
        patient.setId(patientId);

        Mockito.when(medecinRepository.findById(medecinId)).thenReturn(Optional.of(medecin));
        Mockito.when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        DossierMedical dossier = new DossierMedical();
        Mockito.when(dossierMedicalRepository.save(Mockito.any(DossierMedical.class)))
                .thenAnswer(i -> i.getArgument(0));

        ConsultationCreateDTO dto = new ConsultationCreateDTO();
        dto.setExamenClinique("Examen test");
        dto.setType(TypeConsultation.CONSULTATION);

        Mockito.when(consultationRepository.save(Mockito.any(Consultation.class)))
                .thenAnswer(i -> i.getArgument(0));

        // WHEN
        Consultation result = consultationService.createConsultation(dto, medecinId, patientId);

        // THEN
        assertNotNull(result);
        assertEquals("Examen test", result.getExamenClinique());
        assertEquals(medecin, result.getMedecin());
        assertEquals(patient.getDossierMedical(), result.getDossierMedical());
    }

    @Test
    void testCreateConsultation_patientNotFound() {
        UUID medecinId = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();

        Medecin medecin = new Medecin();
        Mockito.when(medecinRepository.findById(medecinId)).thenReturn(Optional.of(medecin));
        Mockito.when(patientRepository.findById(patientId)).thenReturn(Optional.empty());

        ConsultationCreateDTO dto = new ConsultationCreateDTO();

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> consultationService.createConsultation(dto, medecinId, patientId));

        assertEquals("Patient not found", exception.getMessage());
    }
}
