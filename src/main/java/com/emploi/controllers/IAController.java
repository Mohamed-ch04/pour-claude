package com.emploi.controllers;

import com.emploi.models.CV;
import com.emploi.services.AIService;
import com.emploi.services.CVService;
import com.emploi.utils.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class IAController {

    // Onglet Amélioration CV
    @FXML private ComboBox<CV> cvComboIA;
    @FXML private TextField posteViseField;
    @FXML private Button btnAmeliorerCV;
    @FXML private TextArea cvResultArea;

    // Onglet Compétences
    @FXML private TextField posteCompField;
    @FXML private TextArea competencesActuellesArea;
    @FXML private Button btnSuggererComp;
    @FXML private TextArea compResultArea;

    // Onglet Entretien
    @FXML private TextField posteEntretienField;
    @FXML private Spinner<Integer> nbQuestionsSpinner;
    @FXML private Button btnGenererQuestions;
    @FXML private TextArea questionsArea;
    @FXML private TextArea reponseArea;
    @FXML private Button btnEvaluerReponse;
    @FXML private TextArea evaluationArea;

    @FXML private ProgressIndicator loadingIndicator;
    @FXML private Label statusLabel;

    private final AIService aiService = new AIService();
    private final CVService cvService = new CVService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private String derniereQuestion = "";

    @FXML
    public void initialize() {
        loadingIndicator.setVisible(false);

        // Charger CVs de l'utilisateur
        int userId = SessionManager.getInstance().getCurrentUser().getId();
        List<CV> cvs = cvService.getCVsUtilisateur(userId);
        cvComboIA.getItems().setAll(cvs);

        // Spinner questions : 3 à 15
        SpinnerValueFactory<Integer> factory = new SpinnerValueFactory.IntegerSpinnerValueFactory(3, 15, 5);
        nbQuestionsSpinner.setValueFactory(factory);

        // Actions
        btnAmeliorerCV.setOnAction(e -> ameliorerCV());
        btnSuggererComp.setOnAction(e -> suggererCompetences());
        btnGenererQuestions.setOnAction(e -> genererQuestions());
        btnEvaluerReponse.setOnAction(e -> evaluerReponse());
    }

    /** Amélioration du CV */
    private void ameliorerCV() {
        CV cv = cvComboIA.getValue();
        String poste = posteViseField.getText().trim();

        if (cv == null) { showStatus("⚠ Sélectionnez un CV.", true); return; }
        if (poste.isEmpty()) { showStatus("⚠ Indiquez le poste visé.", true); return; }

        String contenuCV = buildContenuCV(cv);
        lancerRequeteIA(() -> aiService.ameliorerCV(contenuCV, poste), cvResultArea);
    }

    /** Suggestions de compétences */
    private void suggererCompetences() {
        String poste = posteCompField.getText().trim();
        String competences = competencesActuellesArea.getText().trim();

        if (poste.isEmpty()) { showStatus("⚠ Indiquez le poste visé.", true); return; }

        lancerRequeteIA(() -> aiService.suggererCompetences(competences, poste), compResultArea);
    }

    /** Génération de questions d’entretien */
    private void genererQuestions() {
        String poste = posteEntretienField.getText().trim();
        int nb = nbQuestionsSpinner.getValue();

        if (poste.isEmpty()) { showStatus("⚠ Indiquez le poste.", true); return; }

        lancerRequeteIA(() -> {
            String result = aiService.genererQuestionsEntretien(poste, "", nb);
            // Stocker la première question pour l’évaluation
            String[] lignes = result.split("\n");
            for (String ligne : lignes) {
                if (!ligne.isBlank()) { derniereQuestion = ligne; break; }
            }
            return result;
        }, questionsArea);
    }

    /** Évaluation de la réponse */
    private void evaluerReponse() {
        String reponse = reponseArea.getText().trim();
        String poste = posteEntretienField.getText().trim();

        if (reponse.isEmpty()) { showStatus("⚠ Écrivez votre réponse d'abord.", true); return; }
        if (derniereQuestion.isEmpty()) { showStatus("⚠ Générez des questions d'abord.", true); return; }

        lancerRequeteIA(() -> aiService.evaluerReponse(derniereQuestion, reponse, poste), evaluationArea);
    }

    /** Lancer une requête IA avec indicateur de chargement */
    private void lancerRequeteIA(java.util.function.Supplier<String> tache, TextArea cible) {
        setLoading(true);
        cible.setText("⏳ Analyse en cours...");

        executor.submit(() -> {
            String resultat = tache.get();
            Platform.runLater(() -> {
                cible.setText(resultat);
                setLoading(false);
                showStatus("✅ Analyse terminée", false);
            });
        });
    }

    /** Construire le contenu du CV */
    private String buildContenuCV(CV cv) {
        StringBuilder sb = new StringBuilder();
        if (cv.getResume() != null)       sb.append("Résumé : ").append(cv.getResume()).append("\n");
        if (cv.getCompetences() != null)  sb.append("Compétences : ").append(cv.getCompetences()).append("\n");
        if (cv.getExperiences() != null)  sb.append("Expériences : ").append(cv.getExperiences()).append("\n");
        if (cv.getFormations() != null)   sb.append("Formations : ").append(cv.getFormations()).append("\n");
        return sb.toString();
    }

    /** Gestion du chargement */
    private void setLoading(boolean loading) {
        loadingIndicator.setVisible(loading);
        btnAmeliorerCV.setDisable(loading);
        btnSuggererComp.setDisable(loading);
        btnGenererQuestions.setDisable(loading);
        btnEvaluerReponse.setDisable(loading);
    }

    /** Affichage du statut */
    private void showStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c; -fx-font-weight: bold;"
                : "-fx-text-fill: #27ae60; -fx-font-weight: bold;");
    }
}
