package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.CreateRendezVousRequest;
import com.cabinet.backend.dto.RendezVousStatsDTO;
import com.cabinet.backend.dto.UpdateRendezVousRequest;
import com.cabinet.backend.entity.Cabinet;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.MotifRendezVous;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.repository.SecretaireRepository;
import com.cabinet.backend.repository.CabinetRepository;
import com.cabinet.backend.repository.PatientRepository;
import com.cabinet.backend.repository.RendezVousGestionRepository;
import com.cabinet.backend.service.RendezVousGestionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class RendezVousGestionServiceImpl implements RendezVousGestionService {

    private final RendezVousGestionRepository repository;
    private final CabinetRepository cabinetRepository;
    private final PatientRepository patientRepository;
    private final SecretaireRepository secretaireRepository;

    /* =========================
       CONTEXTE CABINET
       ========================= */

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

        // 2. Fallback : premier cabinet trouvé (pour Admin ou autre)
        return cabinetRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Aucun cabinet trouvé en base")
                );
    }

    /* =========================
       VALIDATIONS MÉTIER
       ========================= */

    private void validateDateAndHeure(
            LocalDate date,
            LocalTime heure,
            UUID rdvId
    ) {

        // ❌ date passée
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Impossible de créer un rendez-vous dans le passé"
            );
        }

        // ❌ créneau déjà pris
        boolean exists = repository
                .existsByCabinet_IdAndDateRVAndHeureRdvAndIdRendezVousNot(
                        getCurrentCabinet().getId(),
                        date,
                        heure,
                        rdvId == null ? UUID.randomUUID() : rdvId
                );

        if (exists) {
            throw new IllegalStateException(
                    "Ce créneau est déjà réservé"
            );
        }
    }

    /* =========================
       LISTES
       ========================= */

    @Override
    public List<RendezVous> getRendezVousByDate(LocalDate date) {
        return repository.findByCabinet_IdAndDateRVOrderByHeureRdvAsc(
                getCurrentCabinet().getId(),
                date
        );
    }

    @Override
    public List<RendezVous> getRendezVousBetween(LocalDate start, LocalDate end) {
        return repository
                .findByCabinet_IdAndDateRVBetweenOrderByDateRVAscHeureRdvAsc(
                        getCurrentCabinet().getId(),
                        start,
                        end
                );
    }

    @Override
    public List<RendezVous> getRendezVousByStatut(StatutRdv statut) {
        return repository.findByCabinet_IdAndStatut(
                getCurrentCabinet().getId(),
                statut
        );
    }

    /* =========================
       AJOUT RDV
       ========================= */

    @Override
    public RendezVous ajouterRendezVous(CreateRendezVousRequest req) {

        Cabinet cabinet = getCurrentCabinet();

        validateDateAndHeure(
                req.getDateRV(),
                req.getHeureRdv(),
                null
        );

        Patient patient = patientRepository.findByCin(req.getCin())
                .orElseGet(() ->
                        patientRepository.save(
                                Patient.builder()
                                        .cin(req.getCin())
                                        .nom(req.getNom())
                                        .prenom(req.getPrenom())
                                        .tel(req.getTel())
                                        .cabinet(cabinet)
                                        .build()
                        )
                );

        RendezVous rdv = RendezVous.builder()
                .cabinet(cabinet)
                .patient(patient)
                .dateRV(req.getDateRV())
                .heureRdv(req.getHeureRdv())
                .motif(MotifRendezVous.valueOf(req.getMotif()))
                .statut(StatutRdv.PLANIFIE)
                .build();

        return repository.save(rdv);
    }

    /* =========================
       MODIFIER RDV
       ========================= */

    @Override
    public RendezVous modifierRendezVous(
            UUID rdvId,
            UpdateRendezVousRequest req
    ) {

        RendezVous rdv = repository.findById(rdvId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rendez-vous introuvable")
                );

        validateDateAndHeure(
                req.getDateRV(),
                req.getHeureRdv(),
                rdvId
        );

        Patient p = rdv.getPatient();
        p.setNom(req.getNom());
        p.setPrenom(req.getPrenom());
        p.setTel(req.getTel());

        rdv.setDateRV(req.getDateRV());
        rdv.setHeureRdv(req.getHeureRdv());
        rdv.setMotif(req.getMotif());

        return repository.save(rdv);
    }

    /* =========================
       SUPPRIMER
       ========================= */

    @Override
    public void supprimerRendezVous(UUID rdvId) {
        repository.deleteById(rdvId);
    }

    /* =========================
       STATUTS
       ========================= */

    @Override
    public RendezVous annuler(UUID rdvId) {
        RendezVous rdv = repository.findById(rdvId).orElseThrow();
        rdv.setStatut(StatutRdv.ANNULEE);
        return repository.save(rdv);
    }

    @Override
    public RendezVous reporter(
            UUID rdvId,
            LocalDate date,
            LocalTime heure
    ) {

        validateDateAndHeure(date, heure, rdvId);

        RendezVous rdv = repository.findById(rdvId).orElseThrow();
        rdv.setDateRV(date);
        rdv.setHeureRdv(heure);
        rdv.setStatut(StatutRdv.REPORTEE);

        return repository.save(rdv);
    }

    @Override
    public RendezVous changerStatut(UUID rdvId, StatutRdv statut) {
        RendezVous rdv = repository.findById(rdvId).orElseThrow();
        rdv.setStatut(statut);
        return repository.save(rdv);
    }

    /* =========================
       STATISTIQUES
       ========================= */

    @Override
    public RendezVousStatsDTO getStatistiques() {

        UUID c = getCurrentCabinet().getId();
        LocalDate today = LocalDate.now();

        return RendezVousStatsDTO.builder()
                .aujourdHui(
                        repository.countByCabinet_IdAndDateRV(c, today)
                )
                .cetteSemaine(
                        repository.countByCabinet_IdAndDateRVBetween(
                                c,
                                today.with(java.time.DayOfWeek.MONDAY),
                                today.with(java.time.DayOfWeek.SUNDAY)
                        )
                )
                .enAttente(
                        repository.countByCabinet_IdAndStatut(
                                c,
                                StatutRdv.EN_ATTENTE
                        )
                )
                .annules(
                        repository.countByCabinet_IdAndStatut(
                                c,
                                StatutRdv.ANNULEE
                        )
                )
                .build();
    }
}
