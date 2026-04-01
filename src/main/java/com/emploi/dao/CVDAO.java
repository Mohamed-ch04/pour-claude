package com.emploi.dao;

import com.emploi.models.CV;
import com.emploi.utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CVDAO {

    public boolean creer(CV cv) {
        String sql = "INSERT INTO cv (user_id, titre, resume, competences, experiences, formations, langues, loisirs, date_creation, date_modification) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, cv.getUserId());
            ps.setString(2, cv.getTitre());
            ps.setString(3, cv.getResume());
            ps.setString(4, cv.getCompetences());
            ps.setString(5, cv.getExperiences());
            ps.setString(6, cv.getFormations());
            ps.setString(7, cv.getLangues());
            ps.setString(8, cv.getLoisirs());
            ps.setDate(9, Date.valueOf(LocalDate.now()));
            ps.setDate(10, Date.valueOf(LocalDate.now()));

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) cv.setId(rs.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[CVDAO] Erreur création : " + e.getMessage());
        }
        return false;
    }

    public boolean mettreAJour(CV cv) {
        String sql = "UPDATE cv SET titre=?, resume=?, competences=?, experiences=?, formations=?, langues=?, loisirs=?, date_modification=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cv.getTitre());
            ps.setString(2, cv.getResume());
            ps.setString(3, cv.getCompetences());
            ps.setString(4, cv.getExperiences());
            ps.setString(5, cv.getFormations());
            ps.setString(6, cv.getLangues());
            ps.setString(7, cv.getLoisirs());
            ps.setDate(8, Date.valueOf(LocalDate.now()));
            ps.setInt(9, cv.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CVDAO] Erreur mise à jour : " + e.getMessage());
        }
        return false;
    }

    public boolean supprimer(int cvId) {
        String sql = "DELETE FROM cv WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cvId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[CVDAO] Erreur suppression : " + e.getMessage());
        }
        return false;
    }

    public List<CV> getCVsByUser(int userId) {
        List<CV> cvs = new ArrayList<>();
        String sql = "SELECT * FROM cv WHERE user_id=? ORDER BY date_modification DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) cvs.add(mapCV(rs));
        } catch (SQLException e) {
            System.err.println("[CVDAO] Erreur récupération : " + e.getMessage());
        }
        return cvs;
    }

    public CV getById(int cvId) {
        String sql = "SELECT * FROM cv WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cvId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapCV(rs);
        } catch (SQLException e) {
            System.err.println("[CVDAO] Erreur getById : " + e.getMessage());
        }
        return null;
    }

    private CV mapCV(ResultSet rs) throws SQLException {
        CV cv = new CV();
        cv.setId(rs.getInt("id"));
        cv.setUserId(rs.getInt("user_id"));
        cv.setTitre(rs.getString("titre"));
        cv.setResume(rs.getString("resume"));
        cv.setCompetences(rs.getString("competences"));
        cv.setExperiences(rs.getString("experiences"));
        cv.setFormations(rs.getString("formations"));
        cv.setLangues(rs.getString("langues"));
        cv.setLoisirs(rs.getString("loisirs"));
        Date dc = rs.getDate("date_creation");
        Date dm = rs.getDate("date_modification");
        if (dc != null) cv.setDateCreation(dc.toLocalDate());
        if (dm != null) cv.setDateModification(dm.toLocalDate());
        return cv;
    }
}
