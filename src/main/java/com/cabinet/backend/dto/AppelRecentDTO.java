package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppelRecentDTO {

    private String nomPatient;
    private String telephone;
    private String type;     // RDV | Annulation | Résultat
    private String temps;    // ex: "il y a 10 min"
}
