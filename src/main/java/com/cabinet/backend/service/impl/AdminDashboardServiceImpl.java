package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.*;
import com.cabinet.backend.entity.*;
import com.cabinet.backend.repository.*;
import com.cabinet.backend.service.AdminDashboardService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final CabinetRepository cabinetRepository;
    private final MedecinRepository medecinRepository;
    private final SecretaireRepository secretaireRepository;
    private final PatientRepository patientRepository;
    private final MedicamentRepository medicamentRepository;

    public AdminDashboardServiceImpl(
            CabinetRepository cabinetRepository,
            MedecinRepository medecinRepository,
            SecretaireRepository secretaireRepository,
            PatientRepository patientRepository,
            MedicamentRepository medicamentRepository
    ) {
        this.cabinetRepository = cabinetRepository;
        this.medecinRepository = medecinRepository;
        this.secretaireRepository = secretaireRepository;
        this.patientRepository = patientRepository;
        this.medicamentRepository = medicamentRepository;
    }

    @Override
    public AdminDashboardDto getDashboard() {
        AdminDashboardDto dto = new AdminDashboardDto();

        // Statistiques principales
        dto.setTotalCabinets(cabinetRepository.count());
        dto.setCabinetsActifs(cabinetRepository.countByActifTrue());
        dto.setTotalMedecins(medecinRepository.count());
        dto.setMedecinsActifs(medecinRepository.countByActifTrue());
        dto.setTotalSecretaires(secretaireRepository.count());
        dto.setSecretairesActifs(secretaireRepository.countByActifTrue());
        dto.setTotalMedicaments(medicamentRepository.count());

        // Liste des cabinets avec détails
        dto.setCabinets(getCabinetsDetails());

        // Liste des médecins
        dto.setMedecins(getMedecinsDetails());

        // Liste des secrétaires
        dto.setSecretaires(getSecretairesDetails());

        // Liste des médicaments
        dto.setMedicaments(getMedicamentsDetails());

        // Alertes
        dto.setAlertes(getAlertes());

        return dto;
    }

    private List<CabinetDetailDto> getCabinetsDetails() {
        return cabinetRepository.findAll().stream()
                .map(cabinet -> {
                    Medecin medecin = cabinet.getMedecin();
                    Integer nombrePatients = patientRepository.countByCabinet(cabinet);

                    // Calcul jours restants (exemple: 30 jours d'abonnement)
                    long joursRestants = ChronoUnit.DAYS.between(
                            LocalDate.now(),
                            cabinet.getDateCreation().plusDays(30)
                    );

                    return CabinetDetailDto.builder()
                            .id(cabinet.getId().toString())
                            .nom(cabinet.getNom())
                            .specialite(cabinet.getSpecialite())
                            .siege(cabinet.getSiege())
                            .actif(cabinet.getActif())
                            .medecinNom(medecin != null ?
                                    "Dr. " + medecin.getNom() + " " + medecin.getPrenom() : null)
                            .medecinEmail(medecin != null ? medecin.getEmail() : null)
                            .nombrePatients(nombrePatients)
                            .dateCreation(cabinet.getDateCreation())
                            .joursRestants((int) joursRestants)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<MedecinDetailDto> getMedecinsDetails() {
        return medecinRepository.findAll().stream()
                .map(medecin -> MedecinDetailDto.builder()
                        .id(medecin.getId().toString())
                        .nom(medecin.getNom())
                        .prenom(medecin.getPrenom())
                        .specialite(medecin.getSpecialite())
                        .cabinetNom(medecin.getCabinet() != null ?
                                medecin.getCabinet().getNom() : null)
                        .email(medecin.getEmail())
                        .telephone(medecin.getNumTel())
                        .actif(medecin.getActif())
                        .build())
                .collect(Collectors.toList());
    }

    private List<SecretaireDetailDto> getSecretairesDetails() {
        return secretaireRepository.findAll().stream()
                .map(secretaire -> SecretaireDetailDto.builder()
                        .id(secretaire.getId().toString())
                        .nom(secretaire.getNom())
                        .prenom(secretaire.getPrenom())
                        .cabinetNom(secretaire.getCabinet() != null ?
                                secretaire.getCabinet().getNom() : null)
                        .email(secretaire.getEmail())
                        .telephone(secretaire.getNumTel())
                        .actif(secretaire.getActif())
                        .build())
                .collect(Collectors.toList());
    }

    private List<MedicamentDto> getMedicamentsDetails() {
        return medicamentRepository.findAll().stream()
                .map(medicament -> MedicamentDto.builder()
                        .id(medicament.getId().toString())
                        .nom(medicament.getNom())
                        .build())
                .collect(Collectors.toList());
    }

    private List<AlerteDto> getAlertes() {
        List<AlerteDto> alertes = new ArrayList<>();

        // Alertes pour cabinets avec abonnement expirant
        cabinetRepository.findAll().forEach(cabinet -> {
            long joursRestants = ChronoUnit.DAYS.between(
                    LocalDate.now(),
                    cabinet.getDateCreation().plusDays(30)
            );

            if (joursRestants <= 7 && joursRestants > 0) {
                alertes.add(AlerteDto.builder()
                        .cabinetNom(cabinet.getNom())
                        .message(joursRestants + " jours restants")
                        .type("URGENT")
                        .build());
            }
        });

        return alertes;
    }
}