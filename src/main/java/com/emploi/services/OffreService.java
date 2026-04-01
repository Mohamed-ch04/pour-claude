package com.emploi.services;

import com.emploi.dao.OffreDAO;
import com.emploi.models.Offre;

import java.util.List;

public class OffreService {
    private final OffreDAO offreDAO = new OffreDAO();

    public String creerOffre(Offre offre) {
        if (offre.getTitre() == null || offre.getTitre().isBlank())
            return "Le titre de l'offre est obligatoire.";
        if (offre.getEntreprise() == null || offre.getEntreprise().isBlank())
            return "L'entreprise est obligatoire.";
        return offreDAO.creer(offre) ? null : "Erreur lors de la création de l'offre.";
    }

    public List<Offre> getToutesLesOffres() {
        return offreDAO.getToutesLesOffres();
    }

    public List<Offre> rechercherOffres(String motCle) {
        if (motCle == null || motCle.isBlank()) return getToutesLesOffres();
        return offreDAO.rechercherOffres(motCle);
    }

    public boolean postuler(int cvId, int offreId) {
        return offreDAO.associerCVOffre(cvId, offreId);
    }

    public List<Offre> getOffresParCV(int cvId) {
        return offreDAO.getOffresByCV(cvId);
    }
}
