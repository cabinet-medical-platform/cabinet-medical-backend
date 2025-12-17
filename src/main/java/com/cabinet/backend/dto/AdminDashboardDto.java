package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDto {

    // Statistiques principales
    private Long totalCabinets;
    private Long cabinetsActifs;
    private Long totalMedecins;
    private Long medecinsActifs;
    private Long totalSecretaires;
    private Long secretairesActifs;
    private Long totalMedicaments;

    // Liste des cabinets avec détails
    private List<CabinetDetailDto> cabinets;

    // Liste des médecins
    private List<MedecinDetailDto> medecins;

    // Liste des secrétaires
    private List<SecretaireDetailDto> secretaires;

    // Liste des médicaments
    private List<MedicamentDto> medicaments;

    // Alertes
    private List<AlerteDto> alertes;
}