package com.emploi.controllers;

import com.emploi.models.CV;
import com.emploi.models.User;
import com.emploi.services.CVService;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class CVController {

    @FXML private ListView<CV> cvListView;
    @FXML private TextField titreField;
    @FXML private TextArea resumeArea;
    @FXML private TextArea competencesArea;
    @FXML private TextArea experiencesArea;
    @FXML private TextArea formationsArea;
    @FXML private TextArea languesArea;
    @FXML private TextArea loisirsArea;
    @FXML private Button btnNouveauCV;
    @FXML private Button btnSauvegarder;
    @FXML private Button btnSupprimer;
    @FXML private Button btnExporterPDF;
    @FXML private Label statusLabel;
    @FXML private VBox formPane;

    private final CVService cvService = new CVService();
    private CV cvSelectionne = null;

    @FXML
    public void initialize() {
        chargerCVs();
        formPane.setVisible(false);

        cvListView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                cvSelectionne = selected;
                afficherCV(selected);
                formPane.setVisible(true);
            }
        });

        btnNouveauCV.setOnAction(e -> nouveauCV());
        btnSauvegarder.setOnAction(e -> sauvegarder());
        btnSupprimer.setOnAction(e -> supprimer());
        btnExporterPDF.setOnAction(e -> exporterPDF());
    }

    private void chargerCVs() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;
        List<CV> cvs = cvService.getCVsUtilisateur(user.getId());
        cvListView.getItems().setAll(cvs);
    }

    private void afficherCV(CV cv) {
        titreField.setText(cv.getTitre() != null ? cv.getTitre() : "");
        resumeArea.setText(cv.getResume() != null ? cv.getResume() : "");
        competencesArea.setText(cv.getCompetences() != null ? cv.getCompetences() : "");
        experiencesArea.setText(cv.getExperiences() != null ? cv.getExperiences() : "");
        formationsArea.setText(cv.getFormations() != null ? cv.getFormations() : "");
        languesArea.setText(cv.getLangues() != null ? cv.getLangues() : "");
        loisirsArea.setText(cv.getLoisirs() != null ? cv.getLoisirs() : "");
    }

    private void nouveauCV() {
        cvSelectionne = null;
        cvListView.getSelectionModel().clearSelection();
        titreField.clear(); resumeArea.clear(); competencesArea.clear();
        experiencesArea.clear(); formationsArea.clear();
        languesArea.clear(); loisirsArea.clear();
        formPane.setVisible(true);
        titreField.requestFocus();
        showStatus("Nouveau CV — remplissez les champs puis sauvegardez.", false);
    }

    private void sauvegarder() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        CV cv = cvSelectionne != null ? cvSelectionne : new CV();
        cv.setUserId(user.getId());
        cv.setTitre(titreField.getText().trim());
        cv.setResume(resumeArea.getText().trim());
        cv.setCompetences(competencesArea.getText().trim());
        cv.setExperiences(experiencesArea.getText().trim());
        cv.setFormations(formationsArea.getText().trim());
        cv.setLangues(languesArea.getText().trim());
        cv.setLoisirs(loisirsArea.getText().trim());

        String erreur;
        if (cvSelectionne == null) {
            erreur = cvService.creerCV(cv);
        } else {
            erreur = cvService.mettreAJour(cv);
        }

        if (erreur == null) {
            showStatus("CV sauvegardé avec succès ✓", false);
            chargerCVs();
            cvSelectionne = cv;
        } else {
            showStatus(erreur, true);
        }
    }

    private void supprimer() {
        if (cvSelectionne == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer ce CV définitivement ?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmation");
        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                cvService.supprimer(cvSelectionne.getId());
                cvSelectionne = null;
                formPane.setVisible(false);
                chargerCVs();
                showStatus("CV supprimé.", false);
            }
        });
    }

    private void exporterPDF() {
        if (cvSelectionne == null) {
            showStatus("Sélectionnez un CV à exporter.", true);
            return;
        }
        User user = SessionManager.getInstance().getCurrentUser();
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Choisir le dossier de destination");
        File dossier = chooser.showDialog((Stage) btnExporterPDF.getScene().getWindow());
        if (dossier != null) {
            String chemin = cvService.exporterPDF(cvSelectionne, user, dossier.getAbsolutePath());
            if (chemin != null) showStatus("PDF exporté : " + chemin, false);
            else showStatus("Erreur lors de l'export PDF.", true);
        }
    }

    private void showStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
    }
}
