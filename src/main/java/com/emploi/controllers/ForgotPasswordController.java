package com.emploi.controllers;

import com.emploi.services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ForgotPasswordController {

    @FXML private TextField emailField;
    @FXML private Label statusLabel;
    @FXML private Button sendBtn;
    @FXML private Hyperlink backToLoginLink;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        sendBtn.setOnAction(e -> handleForgotPassword());
        backToLoginLink.setOnAction(e -> retourLogin());
    }

    private void handleForgotPassword() {
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            statusLabel.setTextFill(javafx.scene.paint.Color.RED);
            statusLabel.setText("Veuillez entrer votre email.");
            statusLabel.setVisible(true);
            return;
        }

        if (!email.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            statusLabel.setTextFill(javafx.scene.paint.Color.RED);
            statusLabel.setText("Adresse email invalide.");
            statusLabel.setVisible(true);
            return;
        }

        boolean success = userService.sendVerificationEmail(email);
        if (success) {
            statusLabel.setTextFill(javafx.scene.paint.Color.GREEN);
            statusLabel.setText("Un email de vérification a été envoyé.");
            statusLabel.setVisible(true);
        } else {
            statusLabel.setTextFill(javafx.scene.paint.Color.RED);
            statusLabel.setText("Adresse email introuvable.");
            statusLabel.setVisible(true);
        }
    }



    private void retourLogin() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            javafx.scene.Parent root = loader.load();
            javafx.stage.Stage stage = (javafx.stage.Stage) backToLoginLink.getScene().getWindow();
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 900, 620);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Connexion — Plateforme Emploi");
        } catch (Exception e) {
            statusLabel.setText("Erreur : " + e.getMessage());
        }
    }
}
