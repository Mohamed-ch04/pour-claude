package com.emploi.services;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.apache.http.HttpException; // Import manquant ajouté

import java.io.IOException;

public class AIService {

    private final Client client = new Client();

    /**
     * Méthode utilitaire pour centraliser les appels et la gestion des erreurs.
     */
    private String executeGeminiCall(String prompt) {
        try {
            GenerateContentResponse response = client.models.generateContent(
                    "gemini-3-flash-preview",
                    prompt,
                    null
            );
            return response.text();
        } catch (IOException | HttpException e) {
            // Capture les deux exceptions pour régler l'erreur de compilation
            return "Erreur lors de l'appel à Gemini : " + e.getMessage();
        }
    }

    public String ameliorerCV(String contenuCV, String posteVise) {
        String prompt = String.format("""
            Tu es un expert RH et coach carrière.
            Voici le contenu d'un CV :
            ---
            %s
            ---
            Poste visé : %s

            Donne des suggestions précises pour améliorer ce CV :
            1. Points forts à mettre en avant
            2. Sections à améliorer ou reformuler
            3. Mots-clés manquants pour ce poste
            4. Version améliorée du résumé/profil

            Réponds en français, de façon structurée et actionnable.
            """, contenuCV, posteVise);

        return executeGeminiCall(prompt);
    }

    public String suggererCompetences(String competencesActuelles, String posteVise) {
        String prompt = String.format("""
            Tu es un expert en recrutement tech.
            Compétences actuelles du candidat : %s
            Poste visé : %s

            Liste les compétences manquantes importantes pour ce poste, classées par priorité :
            - Compétences techniques indispensables
            - Compétences techniques utiles
            - Soft skills recommandées
            - Certifications valorisantes

            Réponds en français avec des explications courtes pour chaque compétence.
            """, competencesActuelles, posteVise);

        return executeGeminiCall(prompt);
    }

    public String genererQuestionsEntretien(String poste, String competences, int nombreQuestions) {
        String prompt = String.format("""
            Tu es un recruteur expérimenté qui prépare un entretien pour le poste : %s
            Compétences du candidat : %s

            Génère exactement %d questions d'entretien variées :
            - Questions comportementales (méthode STAR)
            - Questions techniques spécifiques au poste
            - Questions de mise en situation
            - Une question piège classique

            Pour chaque question, indique le type et ce que le recruteur cherche à évaluer.
            Réponds en français.
            """, poste, competences, nombreQuestions);

        return executeGeminiCall(prompt);
    }

    public String evaluerReponse(String question, String reponse, String poste) {
        String prompt = String.format("""
            Tu es un recruteur expert. Évalue cette réponse d'entretien.

            Poste : %s
            Question : %s
            Réponse du candidat : %s

            Donne :
            1. Note sur 10
            2. Points positifs
            3. Points à améliorer
            4. Suggestion de reformulation

            Sois constructif et encourageant. Réponds en français.
            """, poste, question, reponse);

        return executeGeminiCall(prompt);
    }
}