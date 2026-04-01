package com.emploi.models;

public class Competence {
    private int id;
    private int cvId;
    private String nom;
    private String niveau; // Débutant, Intermédiaire, Avancé, Expert
    private String categorie; // Technique, Langue, Soft skill

    public Competence() {}

    public Competence(String nom, String niveau, String categorie) {
        this.nom = nom;
        this.niveau = niveau;
        this.categorie = categorie;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCvId() { return cvId; }
    public void setCvId(int cvId) { this.cvId = cvId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    @Override
    public String toString() {
        return nom + " (" + niveau + ")";
    }
}
