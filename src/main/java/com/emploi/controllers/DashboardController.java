package com.emploi.controllers;

import com.emploi.models.User;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label userInitialsLabel;
    @FXML private StackPane contentPane;
    @FXML private Button btnCV;
    @FXML private Button btnOffres;
    @FXML private Button btnIA;
    @FXML private Button btnProfil;
    @FXML private Button btnDeconnexion;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Bonjour, " + user.getPrenom() + " !");
            String initiales = String.valueOf(user.getPrenom().charAt(0)).toUpperCase()
                             + String.valueOf(user.getNom().charAt(0)).toUpperCase();
            userInitialsLabel.setText(initiales);
        }

        btnCV.setOnAction(e -> chargerVue("/fxml/cv.fxml"));
        btnOffres.setOnAction(e -> chargerVue("/fxml/offres.fxml"));
        btnIA.setOnAction(e -> chargerVue("/fxml/ia.fxml"));
        btnProfil.setOnAction(e -> chargerVue("/fxml/profil.fxml"));
        btnDeconnexion.setOnAction(e -> deconnecter());

        // Charger la vue CV par défaut
        chargerVue("/fxml/cv.fxml");
        setActive(btnCV);
    }

    private void chargerVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent vue = loader.load();
            contentPane.getChildren().setAll(vue);
        } catch (Exception e) {
            System.err.println("[Dashboard] Erreur chargement vue : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setActive(Button activeBtn) {
        for (Button b : new Button[]{btnCV, btnOffres, btnIA, btnProfil}) {
            b.getStyleClass().remove("nav-active");
        }
        activeBtn.getStyleClass().add("nav-active");
    }

    @FXML private void onNavCV()     { chargerVue("/fxml/cv.fxml");     setActive(btnCV); }
    @FXML private void onNavOffres() { chargerVue("/fxml/offres.fxml"); setActive(btnOffres); }
    @FXML private void onNavIA()     { chargerVue("/fxml/ia.fxml");     setActive(btnIA); }
    @FXML private void onNavProfil() { chargerVue("/fxml/profil.fxml"); setActive(btnProfil); }

    private void deconnecter() {
        SessionManager.getInstance().logout();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnDeconnexion.getScene().getWindow();
            Scene scene = new Scene(root, 900, 620);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Connexion — Plateforme Emploi");
        } catch (Exception e) {
            System.err.println("[Dashboard] Erreur déconnexion : " + e.getMessage());
        }
    }
}
