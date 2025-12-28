package com.cabinet.backend.service;

import java.util.UUID;

public interface OrdonnancePdfService {
    byte[] generatePdf(UUID ordonnanceId);
}
