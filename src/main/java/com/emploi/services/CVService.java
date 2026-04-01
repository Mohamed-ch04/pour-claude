package com.emploi.services;

import com.emploi.dao.CVDAO;
import com.emploi.models.CV;
import com.emploi.models.User;
import com.emploi.utils.PDFExporter;

import java.util.List;

public class CVService {
    private final CVDAO cvDAO = new CVDAO();

    public String creerCV(CV cv) {
        if (cv.getTitre() == null || cv.getTitre().isBlank())
            return "Le titre du CV est obligatoire.";
        return cvDAO.creer(cv) ? null : "Erreur lors de la création du CV.";
    }

    public String mettreAJour(CV cv) {
        if (cv.getTitre() == null || cv.getTitre().isBlank())
            return "Le titre du CV est obligatoire.";
        return cvDAO.mettreAJour(cv) ? null : "Erreur lors de la mise à jour.";
    }

    public boolean supprimer(int cvId) {
        return cvDAO.supprimer(cvId);
    }

    public List<CV> getCVsUtilisateur(int userId) {
        return cvDAO.getCVsByUser(userId);
    }

    public CV getCV(int cvId) {
        return cvDAO.getById(cvId);
    }

    public String exporterPDF(CV cv, User user, String dossier) {
        String chemin = PDFExporter.exportCV(cv, user, dossier);
        if (chemin != null) return chemin;
        return null;
    }
}
