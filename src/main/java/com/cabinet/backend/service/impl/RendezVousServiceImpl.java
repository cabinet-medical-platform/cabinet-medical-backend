package com.cabinet.backend.service.impl;

import com.cabinet.backend.dto.RendezVousDTO;
import com.cabinet.backend.dto.RendezVousStatsDTO;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.enums.StatutRdv;
import com.cabinet.backend.mapper.RendezVousMapper;
import com.cabinet.backend.repository.MedecinRepository;
import com.cabinet.backend.repository.RendezVousRepository;
import com.cabinet.backend.service.RendezVousService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RendezVousServiceImpl implements RendezVousService {

    private final RendezVousRepository rendezVousRepository;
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
