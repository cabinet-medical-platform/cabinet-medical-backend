package com.cabinet.backend.repository;

import com.cabinet.backend.dto.RendezVousDashboardDTO;
import com.cabinet.backend.entity.RendezVous;
import com.cabinet.backend.enums.StatutRdv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface RendezVousRepository extends JpaRepository<RendezVous, UUID> {

    // =========================
    // DASHBOARD PRINCIPAL
    // =========================
    @Query("""
        SELECT new com.cabinet.backend.dto.RendezVousDashboardDTO(
            r.id,
            r.dateRV,
            r.heureRdv,
            r.motif,
            r.patient.nom,
            r.patient.prenom,
            r.patient.cin
        )
        FROM RendezVous r
        ORDER BY r.dateRV, r.heureRdv
    """)
    List<RendezVousDashboardDTO> loadDashboard();

    // =========================
    // RDV DU JOUR (SECRÉTAIRE)
    // =========================
    @Query("""
        SELECT r
        FROM RendezVous r
        WHERE r.dateRV = CURRENT_DATE
        ORDER BY r.heureRdv
    """)
    List<RendezVous> findRendezVousDuJour();

    // =========================
    // STATS
    // =========================
    long countByDateRV(LocalDate dateRV);

    long countByStatut(StatutRdv statut);
}
