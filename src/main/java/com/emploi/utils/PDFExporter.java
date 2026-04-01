package com.emploi.utils;

import com.emploi.models.CV;
import com.emploi.models.User;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.io.IOException;

public class PDFExporter {

    private static final DeviceRgb PRIMARY_COLOR = new DeviceRgb(41, 98, 255);
    private static final DeviceRgb LIGHT_GRAY    = new DeviceRgb(245, 245, 245);
    private static final DeviceRgb DARK_TEXT      = new DeviceRgb(30, 30, 30);

    public static String exportCV(CV cv, User user, String outputPath) {
        try {
            String filePath = outputPath + File.separator + "CV_" + user.getNom() + "_" + user.getPrenom() + ".pdf";
            PdfWriter writer = new PdfWriter(filePath);
            PdfDocument pdf  = new PdfDocument(writer);
            Document doc     = new Document(pdf, PageSize.A4);
            doc.setMargins(40, 50, 40, 50);

            // En-tête nom
            Paragraph header = new Paragraph(user.getNomComplet())
                    .setFontSize(28)
                    .setBold()
                    .setFontColor(PRIMARY_COLOR)
                    .setTextAlignment(TextAlignment.CENTER);
            doc.add(header);

            // Titre du CV
            if (cv.getTitre() != null && !cv.getTitre().isEmpty()) {
                doc.add(new Paragraph(cv.getTitre())
                        .setFontSize(14)
                        .setFontColor(new DeviceRgb(100, 100, 100))
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(5));
            }

            // Infos contact
            String contact = "";
            if (user.getEmail() != null) contact += user.getEmail();
            if (user.getTelephone() != null) contact += "  |  " + user.getTelephone();
            if (user.getAdresse() != null) contact += "  |  " + user.getAdresse();
            if (!contact.isEmpty()) {
                doc.add(new Paragraph(contact)
                        .setFontSize(10)
                        .setFontColor(new DeviceRgb(80, 80, 80))
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(15));
            }

            // Séparateur
            doc.add(new Paragraph("─────────────────────────────────────────────────────────────────")
                    .setFontSize(8).setFontColor(new DeviceRgb(200, 200, 200))
                    .setTextAlignment(TextAlignment.CENTER));

            // Résumé
            if (cv.getResume() != null && !cv.getResume().isEmpty()) {
                addSection(doc, "PROFIL");
                doc.add(new Paragraph(cv.getResume()).setFontSize(10).setMarginBottom(10));
            }

            // Expériences
            if (cv.getExperiences() != null && !cv.getExperiences().isEmpty()) {
                addSection(doc, "EXPÉRIENCES PROFESSIONNELLES");
                doc.add(new Paragraph(cv.getExperiences()).setFontSize(10).setMarginBottom(10));
            }

            // Formations
            if (cv.getFormations() != null && !cv.getFormations().isEmpty()) {
                addSection(doc, "FORMATIONS");
                doc.add(new Paragraph(cv.getFormations()).setFontSize(10).setMarginBottom(10));
            }

            // Compétences
            if (cv.getCompetences() != null && !cv.getCompetences().isEmpty()) {
                addSection(doc, "COMPÉTENCES");
                doc.add(new Paragraph(cv.getCompetences()).setFontSize(10).setMarginBottom(10));
            }

            // Langues
            if (cv.getLangues() != null && !cv.getLangues().isEmpty()) {
                addSection(doc, "LANGUES");
                doc.add(new Paragraph(cv.getLangues()).setFontSize(10).setMarginBottom(10));
            }

            doc.close();
            return filePath;

        } catch (Exception e) {
            System.err.println("[PDF] Erreur export : " + e.getMessage());
            return null;
        }
    }

    private static void addSection(Document doc, String title) {
        doc.add(new Paragraph(title)
                .setFontSize(11)
                .setBold()
                .setFontColor(PRIMARY_COLOR)
                .setMarginTop(10)
                .setMarginBottom(4));
    }
}
