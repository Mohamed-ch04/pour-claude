package com.emploi.services;

import com.emploi.dao.UserDAO;
import com.emploi.models.User;
import com.emploi.utils.EmailService;
import org.mindrot.jbcrypt.BCrypt;

import java.util.UUID;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    /** Inscription d'un nouvel utilisateur */
    public String inscrire(String nom, String prenom, String email, String motDePasse, String confirmation) {
        if (nom.isBlank() || prenom.isBlank() || email.isBlank() || motDePasse.isBlank())
            return "Tous les champs obligatoires doivent être remplis.";
        if (!email.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            return "Adresse email invalide.";
        if (!motDePasse.equals(confirmation))
            return "Les mots de passe ne correspondent pas.";
        if (motDePasse.length() < 6)
            return "Le mot de passe doit contenir au moins 6 caractères.";
        if (userDAO.emailExiste(email))
            return "Un compte existe déjà avec cet email.";

        // Hash du mot de passe avant stockage
        String hashed = BCrypt.hashpw(motDePasse, BCrypt.gensalt());
        User user = new User(nom, prenom, email, hashed);

        return userDAO.inscrire(user) ? null : "Erreur lors de l'inscription.";
    }

    /** Connexion utilisateur */
    public User connecter(String email, String motDePasse) {
        if (email.isBlank() || motDePasse.isBlank()) return null;
        User user = userDAO.trouverParEmail(email);

        // Vérification sécurisée : éviter NullPointerException
        if (user != null && user.getMotDePasse() != null && !user.getMotDePasse().isBlank()) {
            if (BCrypt.checkpw(motDePasse, user.getMotDePasse())) {
                return user;
            }
        }
        return null;
    }

    /** Mot de passe oublié : envoi d’un email de vérification */
    public boolean sendVerificationEmail(String email) {
        if (!userDAO.emailExiste(email)) {
            return false;
        }

        // Générer un token unique
        String token = UUID.randomUUID().toString();

        // (Optionnel) enregistrer le token en base pour validation ultérieure
        // userDAO.saveResetToken(email, token);

        // Envoyer un email avec lien de réinitialisation
        String message = "Bonjour,\n\n"
                + "Vous avez demandé à réinitialiser votre mot de passe.\n"
                + "Cliquez sur ce lien pour continuer : "
                + "http://localhost:8080/reset?token=" + token + "\n\n"
                + "Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.";

        EmailService.sendPasswordReset(email, message);
        return true;
    }

    /** Mise à jour du profil utilisateur */
    public boolean mettreAJourProfil(User user) {
        if (user == null || user.getId() == 0) {
            return false;
        }
        return userDAO.mettreAJour(user);
    }
}
