package com.emploi.controllers;

import com.emploi.models.User;
import com.emploi.services.UserService;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ProfilController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private TextField adresseField;
    @FXML private TextField formationField;
    @FXML private ComboBox<String> niveauEtudeCombo;
    @FXML private Button btnSauvegarder;
    @FXML private Label statusLabel;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        niveauEtudeCombo.getItems().addAll("Bac", "Bac+2", "Bac+3", "Bac+4", "Bac+5", "Doctorat");

        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            nomField.setText(user.getNom() != null ? user.getNom() : "");
            prenomField.setText(user.getPrenom() != null ? user.getPrenom() : "");
            emailField.setText(user.getEmail() != null ? user.getEmail() : "");
            emailField.setEditable(false);
            telephoneField.setText(user.getTelephone() != null ? user.getTelephone() : "");
            adresseField.setText(user.getAdresse() != null ? user.getAdresse() : "");
            formationField.setText(user.getFormation() != null ? user.getFormation() : "");
            if (user.getNiveauEtude() != null) niveauEtudeCombo.setValue(user.getNiveauEtude());
        }

        btnSauvegarder.setOnAction(e -> sauvegarder());
    }

    private void sauvegarder() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        user.setNom(nomField.getText().trim());
        user.setPrenom(prenomField.getText().trim());
        user.setTelephone(telephoneField.getText().trim());
        user.setAdresse(adresseField.getText().trim());
        user.setFormation(formationField.getText().trim());
        user.setNiveauEtude(niveauEtudeCombo.getValue());

        boolean ok = userService.mettreAJourProfil(user);
        statusLabel.setText(ok ? "Profil mis à jour ✓" : "Erreur lors de la mise à jour.");
        statusLabel.setStyle(ok ? "-fx-text-fill: #27ae60;" : "-fx-text-fill: #e74c3c;");
    }
}
