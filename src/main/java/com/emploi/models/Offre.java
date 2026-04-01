package com.emploi.models;

import java.time.LocalDate;

public class Offre {
    private int id;
    private String titre;
    private String entreprise;
    private String description;
    private String competencesRequises;
    private String lieu;
    private String typeContrat; // CDI, CDD, Stage, Alternance
    private String salaire;
    private LocalDate datePublication;
    private LocalDate dateExpiration;
    private boolean active;

    public Offre() {
        this.datePublication = LocalDate.now();
        this.active = true;
    }

    public Offre(String titre, String entreprise, String description) {
        this();
        this.titre = titre;
        this.entreprise = entreprise;
        this.description = description;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getEntreprise() { return entreprise; }
    public void setEntreprise(String entreprise) { this.entreprise = entreprise; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCompetencesRequises() { return competencesRequises; }
    public void setCompetencesRequises(String competencesRequises) { this.competencesRequises = competencesRequises; }

    public String getLieu() { return lieu; }
    public void setLieu(String lieu) { this.lieu = lieu; }

    public String getTypeContrat() { return typeContrat; }
    public void setTypeContrat(String typeContrat) { this.typeContrat = typeContrat; }

    public String getSalaire() { return salaire; }
    public void setSalaire(String salaire) { this.salaire = salaire; }

    public LocalDate getDatePublication() { return datePublication; }
    public void setDatePublication(LocalDate datePublication) { this.datePublication = datePublication; }

    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return titre + " — " + entreprise;
    }
}
