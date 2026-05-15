package dao.impl;

import dao.FournisseurDAO;
import model.Fournisseur;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAOImpl implements FournisseurDAO {

    // ==================== FIND ALL ====================
    @Override
    public List<Fournisseur> findAll() {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur ORDER BY nom";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) liste.add(mapResultSet(rs));

        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== FIND BY KEYWORD + PAGINATION ====================
    @Override
    public List<Fournisseur> findByKeyword(String keyword, int limit, int offset) {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur " +
                     "WHERE nom LIKE ? OR email LIKE ? " +
                     "ORDER BY nom LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, limit);
            ps.setInt(4, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapResultSet(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== COUNT BY KEYWORD ====================
    @Override
    public int countByKeyword(String keyword) {
        String sql = "SELECT COUNT(*) FROM fournisseur WHERE nom LIKE ? OR email LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ==================== FIND BY ID ====================
    @Override
    public Fournisseur findById(long id) {
        String sql = "SELECT * FROM fournisseur WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ==================== INSERT ====================
    @Override
    public void insert(Fournisseur f) {
        String sql = "INSERT INTO fournisseur (nom, telephone, email, delai_livraison_jours) " +
                     "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setInt(4, f.getDelaiLivraisonJours());
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== UPDATE ====================
    @Override
    public void update(Fournisseur f) {
        String sql = "UPDATE fournisseur SET nom=?, telephone=?, email=?, " +
                     "delai_livraison_jours=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.getNom());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getEmail());
            ps.setInt(4, f.getDelaiLivraisonJours());
            ps.setLong(5, f.getId());
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== DELETE ====================
    @Override
    public void delete(long id) {
        String sql = "DELETE FROM fournisseur WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== MAPPING ResultSet → Fournisseur ====================
    private Fournisseur mapResultSet(ResultSet rs) throws SQLException {
        Fournisseur f = new Fournisseur();
        f.setId(rs.getLong("id"));
        f.setNom(rs.getString("nom"));
        f.setTelephone(rs.getString("telephone"));
        f.setEmail(rs.getString("email"));
        f.setDelaiLivraisonJours(rs.getInt("delai_livraison_jours"));
        return f;
    }
}