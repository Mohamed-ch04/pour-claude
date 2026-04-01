package com.emploi.dao;

import com.emploi.models.Offre;
import com.emploi.utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OffreDAO {

    public boolean creer(Offre offre) {
        String sql = "INSERT INTO offres (titre, entreprise, description, competences_requises, lieu, type_contrat, salaire, date_publication, active) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, offre.getTitre());
            ps.setString(2, offre.getEntreprise());
            ps.setString(3, offre.getDescription());
            ps.setString(4, offre.getCompetencesRequises());
            ps.setString(5, offre.getLieu());
            ps.setString(6, offre.getTypeContrat());
            ps.setString(7, offre.getSalaire());
            ps.setDate(8, Date.valueOf(LocalDate.now()));
            ps.setBoolean(9, true);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) offre.setId(rs.getInt(1));
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[OffreDAO] Erreur création : " + e.getMessage());
        }
        return false;
    }

    public List<Offre> getToutesLesOffres() {
        List<Offre> offres = new ArrayList<>();
        String sql = "SELECT * FROM offres WHERE active=true ORDER BY date_publication DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) offres.add(mapOffre(rs));
        } catch (SQLException e) {
            System.err.println("[OffreDAO] Erreur liste : " + e.getMessage());
        }
        return offres;
    }

    public List<Offre> rechercherOffres(String motCle) {
        List<Offre> offres = new ArrayList<>();
        String sql = "SELECT * FROM offres WHERE active=true AND (titre LIKE ? OR entreprise LIKE ? OR description LIKE ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + motCle + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) offres.add(mapOffre(rs));
        } catch (SQLException e) {
            System.err.println("[OffreDAO] Erreur recherche : " + e.getMessage());
        }
        return offres;
    }

    public boolean associerCVOffre(int cvId, int offreId) {
        String sql = "INSERT IGNORE INTO cv_offre (cv_id, offre_id, date_candidature) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cvId);
            ps.setInt(2, offreId);
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[OffreDAO] Erreur association : " + e.getMessage());
        }
        return false;
    }

    public List<Offre> getOffresByCV(int cvId) {
        List<Offre> offres = new ArrayList<>();
        String sql = "SELECT o.* FROM offres o JOIN cv_offre co ON o.id=co.offre_id WHERE co.cv_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) offres.add(mapOffre(rs));
        } catch (SQLException e) {
            System.err.println("[OffreDAO] Erreur getOffresByCV : " + e.getMessage());
        }
        return offres;
    }

    private Offre mapOffre(ResultSet rs) throws SQLException {
        Offre o = new Offre();
        o.setId(rs.getInt("id"));
        o.setTitre(rs.getString("titre"));
        o.setEntreprise(rs.getString("entreprise"));
        o.setDescription(rs.getString("description"));
        o.setCompetencesRequises(rs.getString("competences_requises"));
        o.setLieu(rs.getString("lieu"));
        o.setTypeContrat(rs.getString("type_contrat"));
        o.setSalaire(rs.getString("salaire"));
        o.setActive(rs.getBoolean("active"));
        Date dp = rs.getDate("date_publication");
        if (dp != null) o.setDatePublication(dp.toLocalDate());
        return o;
    }
}
