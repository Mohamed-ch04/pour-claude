package com.emploi.dao;

import com.emploi.models.User;
import com.emploi.utils.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    /** Inscription d'un nouvel utilisateur */
    public boolean inscrire(User user) {
        String sql = "INSERT INTO users (nom, prenom, email, mot_de_passe, telephone, adresse, formation, niveau_etude) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            String hash = BCrypt.hashpw(user.getMotDePasse(), BCrypt.gensalt());
            ps.setString(1, user.getNom());
            ps.setString(2, user.getPrenom());
            ps.setString(3, user.getEmail());
            ps.setString(4, hash);
            ps.setString(5, user.getTelephone());
            ps.setString(6, user.getAdresse());
            ps.setString(7, user.getFormation());
            ps.setString(8, user.getNiveauEtude());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) user.setId(rs.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur inscription : " + e.getMessage());
        }
        return false;
    }

    /** Connexion utilisateur */
    public User connecter(String email, String motDePasse) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String hash = rs.getString("mot_de_passe");
                if (BCrypt.checkpw(motDePasse, hash)) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur connexion : " + e.getMessage());
        }
        return null;
    }

    /** Vérifie si un email existe déjà */
    public boolean emailExiste(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur vérification email : " + e.getMessage());
        }
        return false;
    }

    /** Mise à jour des informations utilisateur (hors mot de passe) */
    public boolean mettreAJour(User user) {
        String sql = "UPDATE users SET nom=?, prenom=?, telephone=?, adresse=?, formation=?, niveau_etude=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getNom());
            ps.setString(2, user.getPrenom());
            ps.setString(3, user.getTelephone());
            ps.setString(4, user.getAdresse());
            ps.setString(5, user.getFormation());
            ps.setString(6, user.getNiveauEtude());
            ps.setInt(7, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur mise à jour : " + e.getMessage());
        }
        return false;
    }

    /** Mise à jour du mot de passe (mot de passe oublié) */
    public void updatePassword(String email, String hashedPassword) {
        String sql = "UPDATE users SET mot_de_passe=? WHERE email=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setString(2, email);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur mise à jour mot de passe : " + e.getMessage());
        }
    }
    public User trouverParEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur trouverParEmail : " + e.getMessage());
        }
        return null;
    }



    /** Mapper un ResultSet vers un objet User */
    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setTelephone(rs.getString("telephone"));
        u.setAdresse(rs.getString("adresse"));
        u.setFormation(rs.getString("formation"));
        u.setNiveauEtude(rs.getString("niveau_etude"));
        return u;
    }
}
