package com.emploi.controllers;

import com.emploi.models.CV;
import com.emploi.models.Offre;
import com.emploi.services.CVService;
import com.emploi.services.OffreService;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;

public class OffresController {

    @FXML private ListView<Offre> offresListView;
    @FXML private TextField rechercheField;
    @FXML private Button btnRechercher;
    @FXML private Button btnAjouterOffre;
    @FXML private Button btnPostuler;

    // Formulaire ajout
    @FXML private VBox ajoutPane;
    @FXML private TextField titrePField;
    @FXML private TextField entreprisePField;
    @FXML private TextArea descriptionPArea;
    @FXML private TextField lieuPField;
    @FXML private ComboBox<String> typeContratCombo;
    @FXML private TextField salairePField;
    @FXML private TextArea competencesPArea;
    @FXML private Button btnSauvegarderOffre;
    @FXML private Button btnAnnulerOffre;

    // Détail
    @FXML private VBox detailPane;
    @FXML private Label detailTitreLabel;
    @FXML private Label detailEntrepriseLabel;
    @FXML private Label detailLieuLabel;
    @FXML private Label detailContratLabel;
    @FXML private Label detailSalaireLabel;
    @FXML private TextArea detailDescriptionArea;
    @FXML private ComboBox<CV> cvCombo;
    @FXML private Label statusLabel;

    private final OffreService offreService = new OffreService();
    private final CVService cvService = new CVService();

    @FXML
    public void initialize() {
        ajoutPane.setVisible(false);
        detailPane.setVisible(false);

        typeContratCombo.getItems().addAll("CDI", "CDD", "Stage", "Alternance", "Freelance");

        chargerOffres();
        chargerCVs();

        offresListView.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) afficherDetail(sel);
        });

        btnRechercher.setOnAction(e -> rechercherOffres());
        rechercheField.setOnAction(e -> rechercherOffres());
        btnAjouterOffre.setOnAction(e -> toggleAjout());
        btnSauvegarderOffre.setOnAction(e -> sauvegarderOffre());
        btnAnnulerOffre.setOnAction(e -> ajoutPane.setVisible(false));
        btnPostuler.setOnAction(e -> postuler());
    }

    private void chargerOffres() {
        List<Offre> offres = offreService.getToutesLesOffres();
        offresListView.getItems().setAll(offres);
    }

    private void chargerCVs() {
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        List<CV> cvs = cvService.getCVsUtilisateur(userId);
        if (cvCombo != null) cvCombo.getItems().setAll(cvs);
    }

    private void rechercherOffres() {
        String motCle = rechercheField.getText().trim();
        List<Offre> resultats = offreService.rechercherOffres(motCle);
        offresListView.getItems().setAll(resultats);
        showStatus(resultats.size() + " offre(s) trouvée(s)", false);
    }

    private void afficherDetail(Offre offre) {
        ajoutPane.setVisible(false);
        detailPane.setVisible(true);
        detailTitreLabel.setText(offre.getTitre());
        detailEntrepriseLabel.setText(offre.getEntreprise());
        detailLieuLabel.setText(offre.getLieu() != null ? offre.getLieu() : "Non précisé");
        detailContratLabel.setText(offre.getTypeContrat() != null ? offre.getTypeContrat() : "Non précisé");
        detailSalaireLabel.setText(offre.getSalaire() != null ? offre.getSalaire() : "Non précisé");
        detailDescriptionArea.setText(offre.getDescription() != null ? offre.getDescription() : "");
    }

    private void toggleAjout() {
        ajoutPane.setVisible(!ajoutPane.isVisible());
        detailPane.setVisible(false);
    }

    private void sauvegarderOffre() {
        Offre offre = new Offre();
        offre.setTitre(titrePField.getText().trim());
        offre.setEntreprise(entreprisePField.getText().trim());
        offre.setDescription(descriptionPArea.getText().trim());
        offre.setLieu(lieuPField.getText().trim());
        offre.setTypeContrat(typeContratCombo.getValue());
        offre.setSalaire(salairePField.getText().trim());
        offre.setCompetencesRequises(competencesPArea.getText().trim());

        String erreur = offreService.creerOffre(offre);
        if (erreur == null) {
            showStatus("Offre ajoutée avec succès ✓", false);
            ajoutPane.setVisible(false);
            chargerOffres();
            titrePField.clear(); entreprisePField.clear();
            descriptionPArea.clear(); lieuPField.clear();
            salairePField.clear(); competencesPArea.clear();
        } else {
            showStatus(erreur, true);
        }
    }

    private void postuler() {
        Offre offre = offresListView.getSelectionModel().getSelectedItem();
        CV cv = cvCombo.getValue();
        if (offre == null) { showStatus("Sélectionnez une offre.", true); return; }
        if (cv == null)    { showStatus("Sélectionnez un CV.", true); return; }

        boolean ok = offreService.postuler(cv.getId(), offre.getId());
        showStatus(ok ? "Candidature enregistrée ✓" : "Déjà candidaté ou erreur.", !ok);
    }

    private void showStatus(String msg, boolean isError) {
        if (statusLabel != null) {
            statusLabel.setText(msg);
            statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
        }
    }
}
