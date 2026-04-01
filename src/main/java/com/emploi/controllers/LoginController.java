package com.emploi.controllers;

import com.emploi.models.User;
import com.emploi.services.UserService;
import com.emploi.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginBtn;
    @FXML private Hyperlink registerLink;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        loginBtn.setOnAction(e -> handleLogin());
        registerLink.setOnAction(e -> ouvrirInscription());
        // Permettre login avec Entrée
        passwordField.setOnAction(e -> handleLogin());
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String mdp   = passwordField.getText();

        if (email.isEmpty() || mdp.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        User user = userService.connecter(email, mdp);
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            ouvrirDashboard();
        } else {
            showError("Email ou mot de passe incorrect.");
            passwordField.clear();
        }
    }

    private void ouvrirDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginBtn.getScene().getWindow();
            Scene scene = new Scene(root, 1100, 700);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Tableau de bord — Plateforme Emploi");
        } catch (Exception e) {
            showError("Erreur de chargement : " + e.getMessage());
        }
    }

    private void ouvrirInscription() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) registerLink.getScene().getWindow();
            Scene scene = new Scene(root, 900, 680);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
        } catch (Exception e) {
            showError("Erreur : " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
