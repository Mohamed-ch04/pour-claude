package com.emploi.utils;

public class EmailService {

    public static void sendPasswordReset(String to, String newPassword) {
        // Ici tu implémentes l'envoi réel (SMTP ou API)
        // Pour l'instant, on simule avec un affichage console
        System.out.println("=== Email envoyé ===");
        System.out.println("Destinataire : " + to);
        System.out.println("Sujet : Réinitialisation du mot de passe");
        System.out.println("Contenu : Votre nouveau mot de passe est : " + newPassword);
    }
}
