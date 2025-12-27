package com.cabinet.backend.mapper;

import com.cabinet.backend.dto.RendezVousGestionDTO;
import com.cabinet.backend.entity.RendezVous;

public final class RendezVousGestionMapper {

    private RendezVousGestionMapper() {
        // utility class
    }

    public static RendezVousGestionDTO toDTO(RendezVous rdv) {

        if (rdv == null) {
            return null;
        }

        return RendezVousGestionDTO.builder()
                .id(rdv.getIdRendezVous())
                .date(rdv.getDateRV())
                .heure(rdv.getHeureRdv())

                /* ===== PATIENT ===== */
                .patientNom(
                        rdv.getPatient() != null
                                ? rdv.getPatient().getNom() + " " + rdv.getPatient().getPrenom()
                                : null
                )
                .patientCin(
                        rdv.getPatient() != null
                                ? rdv.getPatient().getCin()
                                : null
                )

                /* ===== MEDECIN ===== */
                .medecinNom(
                        rdv.getMedecin() != null
                                ? rdv.getMedecin().getNom()
                                : null
                )

                /* ===== SECRETAIRE ===== */
                .secretaireNom(
                        rdv.getSecretaire() != null
                                ? rdv.getSecretaire().getNom()
                                : null
                )

                /* ===== RDV ===== */
                .motif(
                        rdv.getMotif() != null
                                ? rdv.getMotif().name()
                                : null
                )
                .statut(rdv.getStatut())

                .build();
    }
}
