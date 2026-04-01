package com.emploi.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // ========== CONFIGURATION BASE DE DONNÉES ==========
    // Nom de la base : emploi_platform (à créer/importer dans phpMyAdmin)
    // Utilisateur par défaut Wamp : root
    // Mot de passe par défaut Wamp : vide (""), sauf si tu en as défini un
    private static final String URL      = "jdbc:mysql://localhost:3306/emploi_platform?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "";
    // ===================================================

    private static Connection connection = null;

    /**
     * Retourne une connexion JDBC vers la base MySQL.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Charger le driver MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connexion établie avec succès.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL introuvable : " + e.getMessage());
            }
        }
        return connection;
    }

    /**
     * Ferme proprement la connexion JDBC.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connexion fermée.");
            } catch (SQLException e) {
                System.err.println("[DB] Erreur fermeture : " + e.getMessage());
            }
        }
    }

    // Petit main pour tester rapidement la connexion
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null) {
                System.out.println("[TEST] Connexion OK !");
                DBConnection.closeConnection();
            }
        } catch (SQLException e) {
            System.err.println("[TEST] Erreur connexion : " + e.getMessage());
        }
    }
}
