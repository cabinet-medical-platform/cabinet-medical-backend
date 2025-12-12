package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.*;
import com.cabinet.backend.entity.*;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.enums.TypeConsultation;
import com.cabinet.backend.repository.*;
import com.cabinet.backend.service.MedecinDashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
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

    public MedecinDashboardServiceImpl(MedecinRepository medecinRepository,
                                       RendezVousRepository rendezVousRepository,
                                       ConsultationRepository consultationRepository,
                                       OrdonnanceRepository ordonnanceRepository,
                                       NotificationRepository notificationRepository) {
        this.medecinRepository = medecinRepository;
        this.rendezVousRepository = rendezVousRepository;
        this.consultationRepository = consultationRepository;
        this.ordonnanceRepository = ordonnanceRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public MedecinStatsDTO getStats() {
        Medecin medecin = currentMedecin();
        if (medecin == null) {
            return new MedecinStatsDTO();
        }
        Date today = new Date();
        long consultationsToday = consultationRepository.countByMedecinIdAndDateConsultation(medecin.getId(), today);
        List<RendezVous> rvsToday = rendezVousRepository.findByMedecinIdAndDateRVOrderByHeureRdvAsc(medecin.getId(), LocalDate.now());
        long terminees = rvsToday.stream().filter(rv -> rv.getStatut() == StatutRdv.REALISEE).count();
        long enAttente = rvsToday.stream().filter(rv -> rv.getStatut() == StatutRdv.PLANIFIE || rv.getStatut() == StatutRdv.PRET).count();
        long urgents = rvsToday.stream().filter(rv -> isUrgent(rv.getHeureRdv())).count();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        Date startMonth = cal.getTime();
        cal.add(Calendar.MONTH, 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date endMonth = cal.getTime();
        long ordCount = ordonnanceRepository.countByConsultationMedecinIdAndDateBetween(medecin.getId(), startMonth, endMonth);
        MedecinStatsDTO stats = new MedecinStatsDTO();
        stats.setConsultationsAujourdhui(consultationsToday);
        stats.setTerminees(terminees);
        stats.setPatientsEnAttente(enAttente);
        stats.setUrgents(urgents);
        stats.setOrdinancesEmises(ordCount);
        stats.setLoyerCabinet(new BigDecimal("1200.00"));
        stats.setLoyerEcheance(new SimpleDateFormat("dd/MM").format(new Date()));
        return stats;
    }

    @Override
    public List<RendezVousDTO> getRendezVousToday() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        return rendezVousRepository.findByMedecinIdAndDateRVOrderByHeureRdvAsc(medecin.getId(), LocalDate.now())
                .stream()
                .sorted(Comparator.comparing(RendezVous::getHeureRdv, Comparator.nullsLast(LocalTime::compareTo)))
                .map(this::toRdvDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationDTO> getNotifications() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        return notificationRepository.findByMedecinIdOrderByDateNotificationDesc(medecin.getId())
                .stream()
                .map(n -> {
                    NotificationDTO dto = new NotificationDTO();
                    dto.setId(n.getId());
                    dto.setMessage(n.getMessage());
                    dto.setType(n.getType().name());
                    dto.setPatientNom(n.getPatientNom());
                    dto.setDateNotification(n.getDateNotification() != null ? n.getDateNotification().toString() : "");
                    dto.setTempsEcoule("");
                    dto.setLue(n.isLue());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<PatientDTO> getPatients() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return List.of();
        List<Consultation> consultations = consultationRepository.findByMedecinIdAndDateConsultation(medecin.getId(), new Date());
        Map<UUID, PatientDTO> map = new HashMap<>();
        for (Consultation c : consultations) {
            if (c.getDossierMedical() == null || c.getDossierMedical().getPatient() == null) continue;
            Patient p = c.getDossierMedical().getPatient();
            PatientDTO dto = map.getOrDefault(p.getId(), new PatientDTO());
            dto.setId(p.getId());
            dto.setNom(p.getNom());
            dto.setCin(p.getCin());
            dto.setDossierMedicalId(c.getDossierMedical() != null ? c.getDossierMedical().getIdDossier() : null);
            dto.setDernierVisite(new SimpleDateFormat("yyyy-MM-dd").format(c.getDateConsultation()));
            dto.setCondition(c.getDiagnostic());
            map.put(p.getId(), dto);
        }
        return map.values().stream().sorted(Comparator.comparing(PatientDTO::getNom)).collect(Collectors.toList());
    }

    @Override
    public List<PatientDTO> searchPatients(String query) {
        return getPatients().stream()
                .filter(p -> p.getNom().toLowerCase().contains(query.toLowerCase()) || p.getCin().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public ActiviteMoisDTO getActiviteMois() {
        Medecin medecin = currentMedecin();
        if (medecin == null) return new ActiviteMoisDTO();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        Date startMonth = cal.getTime();
        cal.add(Calendar.MONTH, 1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date endMonth = cal.getTime();
        long consultations = consultationRepository.findByMedecinIdAndDateConsultation(medecin.getId(), new Date()).size();
        long ordonnances = ordonnanceRepository.countByConsultationMedecinIdAndDateBetween(medecin.getId(), startMonth, endMonth);
        ActiviteMoisDTO dto = new ActiviteMoisDTO();
        dto.setConsultations(consultations);
        dto.setConsultationsProgression("+12%");
        dto.setNouveauxPatients(23);
        dto.setNouveauxPatientsProgression("+8%");
        dto.setOrdonnances(ordonnances);
        dto.setOrdonnancesProgression("-5%");
        dto.setTauxSatisfaction(98);
        dto.setTauxSatisfactionProgression("-2%");
        return dto;
    }

    private Medecin currentMedecin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return null;
        String username = auth.getName();
        return medecinRepository.findAll().stream().filter(m -> username.equals(m.getLogin())).findFirst().orElse(null);
    }

    private boolean isUrgent(LocalTime t) {
        if (t == null) return false;
        LocalTime now = LocalTime.now();
        return t.isBefore(now.plusMinutes(30));
    }

    private RendezVousDTO toRdvDto(RendezVous rv) {
        String heure = rv.getHeureRdv() != null ? rv.getHeureRdv().toString() : "";
        String nomPatient = rv.getPatient() != null ? rv.getPatient().getNom() + " " + rv.getPatient().getPrenom() : "";
        String cin = rv.getPatient() != null ? rv.getPatient().getCin() : "";
        String type = rv.getConsultation() != null && rv.getConsultation().getType() != null ? rv.getConsultation().getType().name() : TypeConsultation.CONSULTATION.name();
        String statut = rv.getStatut() != null ? rv.getStatut().name() : "";
        boolean urgent = isUrgent(rv.getHeureRdv());
        RendezVousDTO dto = new RendezVousDTO();
        dto.setId(rv.getIdRendezVous());
        dto.setHeure(heure);
        dto.setNomPatient(nomPatient);
        dto.setCin(cin);
        dto.setType(type);
        dto.setStatut(statut);
        dto.setUrgent(urgent);
        return dto;
    }
}
