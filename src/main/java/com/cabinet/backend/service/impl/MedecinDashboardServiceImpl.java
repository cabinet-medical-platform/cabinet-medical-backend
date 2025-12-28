package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.*;
import com.cabinet.backend.entity.*;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.enums.TypeConsultation;
import com.cabinet.backend.repository.*;
import com.cabinet.backend.mapper.RendezVousMapper;
import com.cabinet.backend.mapper.NotificationMapper;
import com.cabinet.backend.mapper.PatientDashboardMapper;
import com.cabinet.backend.service.MedecinDashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MedecinDashboardServiceImpl implements MedecinDashboardService {

    private final MedecinRepository medecinRepository;
    private final RendezVousRepository rendezVousRepository;
    private final ConsultationRepository consultationRepository;
    private final OrdonnanceRepository ordonnanceRepository;
    private final NotificationRepository notificationRepository;
    private final DossierMedicalRepository dossierMedicalRepository;
    private final RendezVousMapper rendezVousMapper;
    private final NotificationMapper notificationMapper;
    private final PatientDashboardMapper patientDashboardMapper;

    public MedecinDashboardServiceImpl(MedecinRepository medecinRepository,
                                       RendezVousRepository rendezVousRepository,
                                       ConsultationRepository consultationRepository,
                                       OrdonnanceRepository ordonnanceRepository,
                                       NotificationRepository notificationRepository,
                                       DossierMedicalRepository dossierMedicalRepository,
                                       RendezVousMapper rendezVousMapper,
                                       NotificationMapper notificationMapper,
                                       PatientDashboardMapper patientDashboardMapper) {
        this.medecinRepository = medecinRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.consultationRepository = consultationRepository;
        this.ordonnanceRepository = ordonnanceRepository;
        this.notificationRepository = notificationRepository;
        this.dossierMedicalRepository = dossierMedicalRepository;
        this.rendezVousMapper = rendezVousMapper;
        this.notificationMapper = notificationMapper;
        this.patientDashboardMapper = patientDashboardMapper;
    }

    @Override
    public MedecinStatsDTO getStats() {
        Medecin medecin = currentMedecin();
        if (medecin == null) {
            return new MedecinStatsDTO();
        }
        LocalDate today = LocalDate.now();
        long consultationsToday = consultationRepository.countByMedecinIdAndDateConsultation(medecin.getId(), today);
        List<RendezVous> rvsToday = rendezVousRepository.findByMedecinIdAndDateRVOrderByHeureRdvAsc(medecin.getId(), LocalDate.now());
        long terminees = rvsToday.stream().filter(rv -> rv.getStatut() == StatutRdv.REALISEE).count();
        long enAttente = rvsToday.stream().filter(rv -> rv.getStatut() == StatutRdv.PLANIFIE).count();
        long urgents = rvsToday.stream().filter(rv -> rv.getStatut() == StatutRdv.PLANIFIE && isUrgent(rv.getHeureRdv())).count();
        LocalDate startMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate endMonth = startMonth.withDayOfMonth(startMonth.lengthOfMonth());
        long ordCount = ordonnanceRepository.countByConsultationMedecinIdAndDateBetween(medecin.getId(), startMonth, endMonth);
        MedecinStatsDTO stats = new MedecinStatsDTO();
        stats.setConsultationsAujourdhui(consultationsToday);
        stats.setTerminees(terminees);
        stats.setPatientsEnAttente(enAttente);
        stats.setUrgents(urgents);
        stats.setOrdinancesEmises(ordCount);
        stats.setLoyerCabinet(new BigDecimal("1200.00"));
        stats.setLoyerEcheance(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM")));
        return stats;
    }

    @Override
    public List<RendezVousDTO> getRendezVousToday() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        return rendezVousRepository.findByMedecinIdAndDateRVOrderByHeureRdvAsc(medecin.getId(), LocalDate.now())
                .stream()
                .sorted(Comparator.comparing(RendezVous::getHeureRdv, Comparator.nullsLast(LocalTime::compareTo)))
                .map(rendezVousMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<RendezVousDTO> getRendezVousByDate(LocalDate date) {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        return rendezVousRepository.findByMedecinIdAndDateRVOrderByHeureRdvAsc(medecin.getId(), targetDate)
                .stream()
                .sorted(Comparator.comparing(RendezVous::getHeureRdv, Comparator.nullsLast(LocalTime::compareTo)))
                .map(rendezVousMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationDTO> getNotifications() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        return notificationRepository.findByMedecinIdOrderByDateNotificationDesc(medecin.getId())
                .stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public NotificationDTO markNotificationLu(java.util.UUID notificationId) {
        if (notificationId == null) return null;
        java.util.Optional<Notification> opt = notificationRepository.findById(notificationId);
        if (opt.isEmpty()) return null;
        Notification n = opt.get();
        Medecin current = currentMedecin();
        if (current == null || n.getMedecin() == null || !current.getId().equals(n.getMedecin().getId())) return null;
        if (n.getStatut() == com.cabinet.backend.enums.NotificationStatut.LUE || n.getStatut() == com.cabinet.backend.enums.NotificationStatut.ACCEPTEE) {
            // already processed, return current state
            return notificationMapper.toDto(n);
        }
        n.setStatut(com.cabinet.backend.enums.NotificationStatut.LUE);
        n.setLue(true);
        n.setReadAt(java.time.LocalDate.now());
        notificationRepository.save(n);
        return notificationMapper.toDto(n);
    }

    @Override
    public ConsultationStartDTO examinerNotification(java.util.UUID notificationId) {
        if (notificationId == null) return null;
        java.util.Optional<Notification> opt = notificationRepository.findById(notificationId);
        if (opt.isEmpty()) return null;
        Notification n = opt.get();
        Medecin current = currentMedecin();
        if (current == null || n.getMedecin() == null || !current.getId().equals(n.getMedecin().getId())) return null;
        if (n.getStatut() == com.cabinet.backend.enums.NotificationStatut.ACCEPTEE) return null;

        n.setStatut(com.cabinet.backend.enums.NotificationStatut.ACCEPTEE);
        notificationRepository.save(n);

        Consultation c = new Consultation();
        c.setType(TypeConsultation.CONSULTATION);
        c.setDateConsultation(java.sql.Date.valueOf(java.time.LocalDate.now()));
        c.setMedecin(n.getMedecin());
        if (n.getPatient() != null) {
            DossierMedical dm = n.getPatient().getDossierMedical();
            c.setDossierMedical(dm);
        }
        Consultation saved = consultationRepository.save(c);

        PatientBriefDTO pb = null;
        if (n.getPatient() != null) {
            pb = PatientBriefDTO.builder()
                    .id(n.getPatient().getId())
                    .nom(n.getPatient().getNom())
                    .prenom(n.getPatient().getPrenom())
                    .cin(n.getPatient().getCin())
                    .build();
        }

        return ConsultationStartDTO.builder()
                .consultationId(saved.getIdConsultation())
                .patient(pb)
                .build();
    }

    @Override
    public List<PatientDto> getPatients() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        List<Consultation> consultations = consultationRepository.findByMedecinIdOrderByDateConsultationDesc(medecin.getId());
        Map<UUID, PatientDto> map = new HashMap<>();
        for (Consultation c : consultations) {
            PatientDto dto = patientDashboardMapper.toDtoFromConsultation(c);
            if (dto != null && dto.getId() != null) {
                map.put(dto.getId(), dto);
            }
        }
        return map.values().stream().sorted(Comparator.comparing(PatientDto::getNom)).collect(Collectors.toList());
    }

    @Override
    public List<PatientDto> searchPatients(String query) {
        return getPatients().stream()
                .filter(p -> p.getNom().toLowerCase().contains(query.toLowerCase()) || p.getCin().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public ActiviteMoisDTO getActiviteMois() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return new ActiviteMoisDTO();
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        LocalDate prevStart = start.minusMonths(1).withDayOfMonth(1);
        LocalDate prevEnd = prevStart.withDayOfMonth(prevStart.lengthOfMonth());

        long consultations = consultationRepository.countByMedecinIdAndDateConsultationBetween(medecin.getId(), start, end);
        long consultationsPrev = consultationRepository.countByMedecinIdAndDateConsultationBetween(medecin.getId(), prevStart, prevEnd);
        long ordonnances = ordonnanceRepository.countByConsultationMedecinIdAndDateBetween(medecin.getId(), start, end);
        long ordonnancesPrev = ordonnanceRepository.countByConsultationMedecinIdAndDateBetween(medecin.getId(), prevStart, prevEnd);

        long nouveauxPatients = 0;
        long nouveauxPatientsPrev = 0;
        if (medecin.getCabinet() != null) {
            UUID cabId = medecin.getCabinet().getId();
            nouveauxPatients = dossierMedicalRepository.countByPatientCabinetIdAndDateCreationBetween(cabId, start, end);
            nouveauxPatientsPrev = dossierMedicalRepository.countByPatientCabinetIdAndDateCreationBetween(cabId, prevStart, prevEnd);
        }

        long rdvTot = rendezVousRepository.countByMedecinIdAndDateRVBetween(medecin.getId(), start, end);
        long rdvReal = rendezVousRepository.countByMedecinIdAndStatutAndDateRVBetween(medecin.getId(), StatutRdv.REALISEE, start, end);
        int satisfaction = rdvTot == 0 ? 0 : (int)Math.round(100.0 * rdvReal / rdvTot);
        long rdvTotPrev = rendezVousRepository.countByMedecinIdAndDateRVBetween(medecin.getId(), prevStart, prevEnd);
        long rdvRealPrev = rendezVousRepository.countByMedecinIdAndStatutAndDateRVBetween(medecin.getId(), StatutRdv.REALISEE, prevStart, prevEnd);
        int satisfactionPrev = rdvTotPrev == 0 ? 0 : (int)Math.round(100.0 * rdvRealPrev / rdvTotPrev);

        ActiviteMoisDTO dto = new ActiviteMoisDTO();
        dto.setConsultations(consultations);
        dto.setConsultationsProgression(progress(consultationsPrev, consultations));
        dto.setNouveauxPatients(nouveauxPatients);
        dto.setNouveauxPatientsProgression(progress(nouveauxPatientsPrev, nouveauxPatients));
        dto.setOrdonnances(ordonnances);
        dto.setOrdonnancesProgression(progress(ordonnancesPrev, ordonnances));
        dto.setTauxSatisfaction(satisfaction);
        dto.setTauxSatisfactionProgression(progressInt(satisfactionPrev, satisfaction));
        return dto;
    }

    @Override
    public MedecinProfileDTO getProfile() {
        Medecin m = currentMedecin();
        if (m == null) return null;
        return MedecinProfileDTO.builder()
                .titre(null)
                .nom(m.getNom())
                .prenom(m.getPrenom())
                .build();
    }

    private String progress(long prev, long curr) {
        if (prev == 0 && curr == 0) return "0%";
        if (prev == 0) return "+100%";
        double p = ((double)curr - prev) / prev * 100.0;
        return String.format("%+d%%", Math.round(p));
    }

    private String progressInt(int prev, int curr) {
        if (prev == 0 && curr == 0) return "0%";
        if (prev == 0) return "+100%";
        double p = ((double)curr - prev) / prev * 100.0;
        return String.format("%+d%%", Math.round(p));
    }

    private Medecin currentMedecin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        String email = auth.getName();
        return medecinRepository.findByEmail(email).orElse(null);
    }


    private boolean isUrgent(LocalTime t) {
        if (t == null) return false;
        LocalTime now = LocalTime.now();
        return t.isBefore(now.plusMinutes(30));
    }


}
