package com.emploi.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CV {
    private int id;
    private int userId;
    private String titre;
    private String resume;
    private String competences;
    private String experiences;
    private String formations;
    private String langues;
    private String loisirs;
    private LocalDate dateCreation;
    private LocalDate dateModification;
    private List<Competence> listeCompetences = new ArrayList<>();

    public CV() {}

    public CV(int userId, String titre) {
        this.userId = userId;
        this.titre = titre;
        this.dateCreation = LocalDate.now();
        this.dateModification = LocalDate.now();
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getResume() { return resume; }
    public void setResume(String resume) { this.resume = resume; }

    public String getCompetences() { return competences; }
    public void setCompetences(String competences) { this.competences = competences; }

    public String getExperiences() { return experiences; }
    public void setExperiences(String experiences) { this.experiences = experiences; }

    public String getFormations() { return formations; }
    public void setFormations(String formations) { this.formations = formations; }

    public String getLangues() { return langues; }
    public void setLangues(String langues) { this.langues = langues; }

    public String getLoisirs() { return loisirs; }
    public void setLoisirs(String loisirs) { this.loisirs = loisirs; }

    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }

    public LocalDate getDateModification() { return dateModification; }
    public void setDateModification(LocalDate dateModification) { this.dateModification = dateModification; }

    public List<Competence> getListeCompetences() { return listeCompetences; }
    public void setListeCompetences(List<Competence> listeCompetences) { this.listeCompetences = listeCompetences; }

    @Override
    public String toString() {
        return titre != null ? titre : "CV sans titre";
    }
}
