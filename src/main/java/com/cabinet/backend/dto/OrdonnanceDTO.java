package com.cabinet.backend.dto;

import com.cabinet.backend.enums.OrdonnanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdonnanceDTO {
    private OrdonnanceType type;
    private String contenu;
    private List<UUID> medicamentIds;
}
