package com.emploi.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class AIService {

    // ========== REMPLACEZ PAR VOTRE CLÉ API GEMINI ==========
    private static final String API_KEY = "VOTRE_CLE_API_GEMINI";
    // =========================================================

    private static final String API_URL =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + API_KEY;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    private final Gson gson = new Gson();

    /**
     * Améliore le contenu d'un CV
     */
    public String ameliorerCV(String contenuCV, String posteVise) {
        String prompt = """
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
            """.formatted(contenuCV, posteVise);

        return envoyerRequete(prompt);
    }

    /**
     * Suggère des compétences manquantes
     */
    public String suggererCompetences(String competencesActuelles, String posteVise) {
        String prompt = """
            Tu es un expert en recrutement tech.
            Compétences actuelles du candidat : %s
            Poste visé : %s
            
            Liste les compétences manquantes importantes pour ce poste, classées par priorité :
            - Compétences techniques indispensables
            - Compétences techniques utiles
            - Soft skills recommandées
            - Certifications valorisantes
            
            Réponds en français avec des explications courtes pour chaque compétence.
            """.formatted(competencesActuelles, posteVise);

        return envoyerRequete(prompt);
    }

    /**
     * Génère des questions d'entretien simulé
     */
    public String genererQuestionsEntretien(String poste, String competences, int nombreQuestions) {
        String prompt = """
            Tu es un recruteur expérimenté qui prépare un entretien pour le poste : %s
            Compétences du candidat : %s
            
            Génère exactement %d questions d'entretien variées :
            - Questions comportementales (méthode STAR)
            - Questions techniques spécifiques au poste
            - Questions de mise en situation
            - Une question piège classique
            
            Pour chaque question, indique le type et ce que le recruteur cherche à évaluer.
            Réponds en français.
            """.formatted(poste, competences, nombreQuestions);

        return envoyerRequete(prompt);
    }

    /**
     * Évalue une réponse d'entretien
     */
    public String evaluerReponse(String question, String reponse, String poste) {
        String prompt = """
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
            """.formatted(poste, question, reponse);

        return envoyerRequete(prompt);
    }

    private String envoyerRequete(String prompt) {
        JsonObject requestBody = new JsonObject();
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();

        part.addProperty("text", prompt);
        parts.add(part);
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);

        // Paramètres de génération
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", 0.7);
        generationConfig.addProperty("maxOutputTokens", 2048);
        requestBody.add("generationConfig", generationConfig);

        RequestBody body = RequestBody.create(
                gson.toJson(requestBody),
                MediaType.get("application/json")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return "Erreur API Gemini : " + response.code() + " - " + response.message();
            }
            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            return jsonResponse
                    .getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString();

        } catch (IOException e) {
            return "Erreur de connexion à l'API : " + e.getMessage();
        }
    }
}
