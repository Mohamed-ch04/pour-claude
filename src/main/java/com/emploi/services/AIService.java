package com.emploi.services;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

public class AIService {

    private final Client client = new Client();
    private static final String MODEL = "gemini-3-flash-preview";

    /**
     * Méthode utilitaire pour centraliser les appels et la gestion des erreurs.
     */
    private String executeGeminiCall(String prompt) {
        try {
            GenerateContentResponse response = client.models.generateContent(
                    MODEL,
                    prompt,
                    null
            );
            return response.text();
        } catch (Exception e) {
            // Capture toute exception pour éviter les crashs
            return "⚠ Erreur lors de l'appel à Gemini : " + e.getMessage();
        }
    }

    /** Amélioration du CV */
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

    /** Suggestions de compétences */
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

            Réponds en français avec des explications courtes et motivantes pour chaque compétence.
            """, competencesActuelles, posteVise);

        return executeGeminiCall(prompt);
    }

    /** Génération de questions d’entretien */
    public String genererQuestionsEntretien(String poste, String competences, int nombreQuestions) {
        String prompt = String.format("""
            Tu es un recruteur expérimenté qui prépare un entretien pour le poste : %s
            Compétences du candidat : %s

            Génère exactement %d questions d'entretien variées :
            - Questions comportementales (méthode STAR)
            - Questions techniques spécifiques au poste
            - Questions de mise en situation
            - Une question piège classique

            Pour chaque question, indique :
            - Le type de question
            - Ce que le recruteur cherche à évaluer

            Réponds en français, de façon claire et structurée.
            """, poste, competences, nombreQuestions);

        return executeGeminiCall(prompt);
    }

    /** Évaluation d’une réponse d’entretien */
    public String evaluerReponse(String question, String reponse, String poste) {
        String prompt = String.format("""
            Tu es un recruteur expert. Évalue cette réponse d'entretien.

            Poste : %s
            Question : %s
            Réponse du candidat : %s

            Donne :
            1. Une note sur 10
            2. Points positifs
            3. Points à améliorer
            4. Suggestion de reformulation

            Sois constructif, encourageant et motivant. Réponds en français.
            """, poste, question, reponse);

        return executeGeminiCall(prompt);
    }
}
