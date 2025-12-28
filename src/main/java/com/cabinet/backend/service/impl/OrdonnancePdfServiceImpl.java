package com.cabinet.backend.service.impl;

import com.cabinet.backend.entity.Ordonnance;
import com.cabinet.backend.entity.Medicament;
import com.cabinet.backend.entity.Consultation;
import com.cabinet.backend.entity.Patient;
import com.cabinet.backend.entity.Medecin;
import com.cabinet.backend.repository.OrdonnanceRepository;
import com.cabinet.backend.service.OrdonnancePdfService;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrdonnancePdfServiceImpl implements OrdonnancePdfService {

    private final OrdonnanceRepository ordonnanceRepository;

    @Override
    public byte[] generatePdf(UUID ordonnanceId) {
        Ordonnance ordonnance = ordonnanceRepository.findById(ordonnanceId)
                .orElseThrow(() -> new RuntimeException("Ordonnance not found"));

        Consultation consultation = ordonnance.getConsultation();
        if (consultation == null) {
             throw new RuntimeException("Consultation not found for ordonnance");
        }
        Medecin medecin = consultation.getMedecin();
        
        // Retrieve patient via DossierMedical
        if (consultation.getDossierMedical() == null || consultation.getDossierMedical().getPatient() == null) {
            throw new RuntimeException("Patient info not found");
        }
        Patient patient = consultation.getDossierMedical().getPatient();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);

            document.open();

            // Header: Cabinet Info
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph header = new Paragraph("CABINET MÉDICAL", headerFont);
            header.setAlignment(Element.ALIGN_CENTER);
            document.add(header);

            if (medecin.getCabinet() != null) {
                Paragraph cabinetName = new Paragraph(medecin.getCabinet().getNom());
                cabinetName.setAlignment(Element.ALIGN_CENTER);
                document.add(cabinetName);
            }

            document.add(new Paragraph("\n"));

            // Medecin Info
            Paragraph medecinInfo = new Paragraph("Dr. " + medecin.getNom() + " " + medecin.getPrenom());
            medecinInfo.setAlignment(Element.ALIGN_LEFT);
            document.add(medecinInfo);
            document.add(new Paragraph("Spécialité: " + medecin.getSpecialite()));

            document.add(new Paragraph("\n------------------------------------------------------------\n"));

            // Patient Info & Date
            Paragraph dateLoc = new Paragraph("Date: " + ordonnance.getDate());
            dateLoc.setAlignment(Element.ALIGN_RIGHT);
            document.add(dateLoc);

            Paragraph patientInfo = new Paragraph("Patient: " + patient.getNom() + " " + patient.getPrenom());
            document.add(patientInfo);

             document.add(new Paragraph("\n\n"));

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Font.UNDERLINE);
            Paragraph title = new Paragraph("ORDONNANCE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("\n\n"));

            // Content
            Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            if (ordonnance.getContenu() != null && !ordonnance.getContenu().isBlank()) {
                document.add(new Paragraph(ordonnance.getContenu(), contentFont));
            }

            if (ordonnance.getMedicaments() != null && !ordonnance.getMedicaments().isEmpty()) {
                com.lowagie.text.List list = new com.lowagie.text.List(com.lowagie.text.List.UNORDERED);
                for (Medicament m : ordonnance.getMedicaments()) {
                    list.add(new ListItem(m.getNom(), contentFont));
                }
                document.add(list);
            }

            // Footer
            document.add(new Paragraph("\n\n\n"));
            Paragraph footer = new Paragraph("Signature", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10));
            footer.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
}
