package com.cabinet.backend.dto.Admin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SubscriptionStatsDto {
    private long actifs;
    private long expirentBientot;
    private long expires;
}
