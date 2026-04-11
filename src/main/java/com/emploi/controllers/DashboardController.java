package com.emploi.controllers;

import com.emploi.models.User;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.util.Arrays;
import java.util.List;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label userInitialsLabel;
    @FXML private StackPane contentPane;

    // Boutons de navigation
    @FXML private Button btnCV;
    @FXML private Button btnOffres;
    @FXML private Button btnIA;
    @FXML private Button btnProfil;
    @FXML private Button btnDeconnexion;
    @FXML private Button btnNotifications;

    @FXML
    public void initialize() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Bonjour, " + user.getPrenom() + " !");

            // Sécurité pour les initiales (évite crash si nom/prénom trop court)
            String p = (user.getPrenom() != null && !user.getPrenom().isEmpty()) ? user.getPrenom().substring(0, 1) : "";
            String n = (user.getNom() != null && !user.getNom().isEmpty()) ? user.getNom().substring(0, 1) : "";
            userInitialsLabel.setText((p + n).toUpperCase());
        }

        // Vue par défaut : Mon CV
        chargerVue("/fxml/cv.fxml");
        setActive(btnCV);
    }

    /**
     * Charge une sous-vue FXML dans le StackPane central
     */
    private void chargerVue(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent vue = loader.load();

            // Nettoie le contenu précédent et injecte la nouvelle vue
            contentPane.getChildren().setAll(vue);

        } catch (Exception e) {
            System.err.println("[Dashboard] Erreur de chargement : " + fxmlPath);
            e.printStackTrace();
        }
    }

    /**
     * Gère le basculement de la classe CSS 'nav-active'
     */
    private void setActive(Button activeBtn) {
        List<Button> navButtons = Arrays.asList(btnCV, btnOffres, btnIA, btnProfil);

        for (Button b : navButtons) {
            if (b != null) {
                // On retire TOUT ce qui ressemble à la classe active
                b.getStyleClass().removeAll("nav-active");
                // On s'assure que la classe de base est présente
                if (!b.getStyleClass().contains("nav-btn")) {
                    b.getStyleClass().add("nav-btn");
                }
                b.applyCss();
            }
        }

        // On applique le style au bouton sélectionné
        if (activeBtn != null) {
            activeBtn.getStyleClass().add("nav-active");
            activeBtn.requestFocus(); // Force le focus sur le nouveau bouton
        }
    }

    // --- Actions de Navigation ---

    @FXML private void onNavCV()     { chargerVue("/fxml/cv.fxml");     setActive(btnCV); }
    @FXML private void onNavOffres() { chargerVue("/fxml/offres.fxml"); setActive(btnOffres); }
    @FXML private void onNavIA()     { chargerVue("/fxml/ia.fxml");     setActive(btnIA); }
    @FXML private void onNavProfil() { chargerVue("/fxml/profil.fxml"); setActive(btnProfil); }

    /**
     * Gestion du bouton notification (clic)
     */
    @FXML
    private void onShowNotifications() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");
        alert.setHeaderText(null);
        alert.setContentText("Vous n'avez pas de nouvelles notifications.");

        // Centrer l'alerte sur la fenêtre principale
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        stage.setAlwaysOnTop(true);
        alert.showAndWait();
    }

    /**
     * Déconnexion complète
     */
    @FXML
    private void deconnecter() {
        SessionManager.getInstance().logout();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) btnDeconnexion.getScene().getWindow();

            Scene scene = new Scene(root, 900, 620);
            String css = getClass().getResource("/css/style.css").toExternalForm();
            scene.getStylesheets().add(css);

            stage.setScene(scene);
            stage.setTitle("Connexion — CareerBoost");
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {
            System.err.println("[Dashboard] Erreur lors de la déconnexion.");
            e.printStackTrace();
        }
    }
}