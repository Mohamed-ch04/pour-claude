package com.emploi.controllers;

import com.emploi.services.UserService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField telephoneField;
    @FXML private TextField formationField;
    @FXML private ComboBox<String> niveauEtudeCombo;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;
    @FXML private Button registerBtn;
    @FXML private Hyperlink loginLink;

    private final UserService userService = new UserService();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);
        niveauEtudeCombo.getItems().addAll("Bac", "Bac+2", "Bac+3", "Bac+4", "Bac+5", "Doctorat");
        registerBtn.setOnAction(e -> handleRegister());
        loginLink.setOnAction(e -> retourLogin());
    }

    private void handleRegister() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        String erreur = userService.inscrire(
            nomField.getText().trim(),
            prenomField.getText().trim(),
            emailField.getText().trim(),
            passwordField.getText(),
            confirmPasswordField.getText()
        );

        if (erreur != null) {
            showError(erreur);
        } else {
            successLabel.setText("Compte créé avec succès ! Vous pouvez vous connecter.");
            successLabel.setVisible(true);
            clearFields();
        }
    }

    private void clearFields() {
        nomField.clear(); prenomField.clear(); emailField.clear();
        passwordField.clear(); confirmPasswordField.clear();
        telephoneField.clear(); formationField.clear();
        niveauEtudeCombo.getSelectionModel().clearSelection();
    }

    private void retourLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginLink.getScene().getWindow();
            Scene scene = new Scene(root, 900, 620);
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
