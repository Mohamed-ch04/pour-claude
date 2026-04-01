package com.emploi.services;

import com.emploi.dao.UserDAO;
import com.emploi.models.User;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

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

        User user = new User(nom, prenom, email, motDePasse);
        return userDAO.inscrire(user) ? null : "Erreur lors de l'inscription.";
    }

    public User connecter(String email, String motDePasse) {
        if (email.isBlank() || motDePasse.isBlank()) return null;
        return userDAO.connecter(email, motDePasse);
    }

    public boolean mettreAJourProfil(User user) {
        return userDAO.mettreAJour(user);
    }
}
