package com.cabinet.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DossiersStatsDTO {
    private long totalDossiers;
    private long nouveauxCeMois;
    private List<PathologieCountDTO> topPathologies;
    private Map<String, Long> parSexe;
}

