package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousDTO;
import com.cabinet.backend.dto.RendezVousStatsDTO;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.MotifRendezVous;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.mapper.RendezVousMapper;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.SecretaireRepository;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.RendezVousService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class RendezVousServiceImpl implements RendezVousService {

    private final PatientRepository patientRepository;
    private final RendezVousRepository rendezVousRepository;
    private final CabinetRepository cabinetRepository;
    private final SecretaireRepository secretaireRepository;

    /* ================= UTIL ================= */

    private Cabinet getCurrentCabinet() {
        // 1. Essayer de récupérer le cabinet du secrétaire connecté
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            var secretaireOpt = secretaireRepository.findByEmail(email);
            if (secretaireOpt.isPresent()) {
                return secretaireOpt.get().getCabinet();
            }
        }

        // 2. Fallback
        return cabinetRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Aucun cabinet trouvé en base"));
    }

    private RendezVous getRdv(UUID id) {
        return rendezVousRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rendez-vous introuvable"));
    }

    /* ================= CREATE ================= */

    @Override
    public RendezVous createPatientAndRdv(CreateRendezVousRequest request) {

        Cabinet cabinet = getCurrentCabinet();

        // PATIENT (existant ou nouveau)
        Patient patient = patientRepository.findByCin(request.getCin())
                .orElseGet(() -> patientRepository.save(
                        Patient.builder()
                                .cin(request.getCin())
                                .nom(request.getNom())
                                .prenom(request.getPrenom())
                                .tel(request.getTel())
                                .cabinet(cabinet)
                                .build()
                ));

        // VALIDATION HEURE
        LocalTime heure = request.getHeureRdv();

        if (heure.isBefore(LocalTime.of(9, 0)) ||
                heure.isAfter(LocalTime.of(17, 0))) {
            throw new RuntimeException(
                    "Les rendez-vous doivent être entre 09:00 et 17:00"
            );
        }

        // 🚫 UNE SEULE PERSONNE PAR HEURE (CREATE)
        if (rendezVousRepository.countRdvAtSameTime(
                cabinet.getId(),
                request.getDateRV(),
                heure
        ) > 0) {
            throw new RuntimeException("Cette heure est déjà réservée");
        }

        // CRÉATION RDV
        RendezVous rdv = RendezVous.builder()
                .patient(patient)
                .cabinet(cabinet)
                .dateRV(request.getDateRV())
                .heureRdv(heure)
                .motif(MotifRendezVous.valueOf(request.getMotif()))
                .statut(StatutRdv.PLANIFIE)
                .build();

        return rendezVousRepository.save(rdv);
    }

    /* ================= WORKFLOW ================= */

    @Override
    public void patientArrive(UUID rdvId) {
        RendezVous rdv = getRdv(rdvId);

        if (rdv.getStatut() != StatutRdv.PLANIFIE &&
                rdv.getStatut() != StatutRdv.CONFIRMEE) {
            throw new RuntimeException(
                    "Le patient ne peut pas arriver avec le statut : " + rdv.getStatut()
            );
        }

        rdv.setStatut(StatutRdv.EN_ATTENTE);
        rendezVousRepository.save(rdv);
    }

    @Override
    public void startConsultation(UUID rdvId) {
        RendezVous rdv = getRdv(rdvId);

        if (rdv.getStatut() != StatutRdv.EN_ATTENTE) {
            throw new RuntimeException("Le patient n'est pas en salle d'attente");
        }

        rdv.setStatut(StatutRdv.EN_CONSULTATION);
        rendezVousRepository.save(rdv);
    }

    @Override
    public void endConsultation(UUID rdvId) {
        RendezVous rdv = getRdv(rdvId);

        if (rdv.getStatut() != StatutRdv.EN_CONSULTATION) {
            throw new RuntimeException("Le patient n'est pas en consultation");
        }

        rdv.setStatut(StatutRdv.REALISEE);
        rendezVousRepository.save(rdv);
    }

    /* ================= UPDATE ================= */

    @Override
    public RendezVous update(UUID rdvId, UpdateRendezVousRequest request) {

        RendezVous rdv = getRdv(rdvId);
        Patient patient = rdv.getPatient();

        // UPDATE PATIENT
        patient.setNom(request.getNom());
        patient.setPrenom(request.getPrenom());
        patient.setTel(request.getTel());
        patientRepository.save(patient);

        // VALIDATION HEURE
        LocalTime heure = request.getHeureRdv();

        if (heure.isBefore(LocalTime.of(9, 0)) ||
                heure.isAfter(LocalTime.of(17, 0))) {
            throw new RuntimeException(
                    "Les rendez-vous doivent être entre 09:00 et 17:00"
            );
        }

        // 🚫 UNE SEULE PERSONNE PAR HEURE (UPDATE)
        if (rendezVousRepository.countRdvAtSameTimeExcludingSelf(
                rdvId,
                request.getDateRV(),
                heure
        ) > 0) {
            throw new RuntimeException("Cette heure est déjà réservée");
        }

        rdv.setDateRV(request.getDateRV());
        rdv.setHeureRdv(heure);
        rdv.setMotif(request.getMotif());

        return rendezVousRepository.save(rdv);
    }

    /* ================= DELETE ================= */

    @Override
    public void delete(UUID rdvId) {
        rendezVousRepository.deleteById(rdvId);
    }
    private final MedecinRepository medecinRepository;
    private final RendezVousMapper rendezVousMapper;

    public RendezVousServiceImpl(RendezVousRepository rendezVousRepository,
                                 MedecinRepository medecinRepository,
                                 RendezVousMapper rendezVousMapper) {
        this.rendezVousRepository = rendezVousRepository;
        this.medecinRepository = medecinRepository;
        this.rendezVousMapper = rendezVousMapper;
    }

    private Medecin currentMedecin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        String email = auth.getName();
        return medecinRepository.findByEmail(email).orElse(null);
    }

    @Override
    public List<RendezVousDTO> getHistoriqueRendezVous(LocalDate start, LocalDate end, StatutRdv statut) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();

        return rendezVousRepository.findHistorique(medecin.getId(), start, end, statut)
                .stream()
                .map(rendezVousMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public RendezVousStatsDTO getRendezVousStats() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return new RendezVousStatsDTO();

        long total = rendezVousRepository.countByMedecinId(medecin.getId());
        long today = rendezVousRepository.countByMedecinIdAndDateRV(medecin.getId(), LocalDate.now());
        long upcoming = rendezVousRepository.countByMedecinIdAndStatutInAndDateRVGreaterThanEqual(
                medecin.getId(),
                List.of(StatutRdv.PLANIFIE, StatutRdv.EN_ATTENTE),
                LocalDate.now()
        );
        long realised = rendezVousRepository.countByMedecinIdAndStatut(medecin.getId(), StatutRdv.REALISEE);

        double taux = total == 0 ? 0.0 : (double) realised / total * 100;

        return RendezVousStatsDTO.builder()
                .totalRdv(total)
                .rdvAujourdhui(today)
                .rdvAvenir(upcoming)
                .tauxRealisation(taux)
                .build();
    }
}
