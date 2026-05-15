package dao.impl;

import dao.MedicamentDAO;
import model.Medicament;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAOImpl implements MedicamentDAO {

    // ==================== FIND ALL ====================
    @Override
    public List<Medicament> findAll() {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT m.*, f.nom AS fournisseur_nom " +
                     "FROM medicament m " +
                     "LEFT JOIN fournisseur f ON m.fournisseur_id = f.id " +
                     "ORDER BY m.denomination";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) liste.add(mapResultSet(rs));

        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== FIND BY KEYWORD + PAGINATION ====================
    @Override
    public List<Medicament> findByKeyword(String keyword, int limit, int offset) {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT m.*, f.nom AS fournisseur_nom " +
                     "FROM medicament m " +
                     "LEFT JOIN fournisseur f ON m.fournisseur_id = f.id " +
                     "WHERE m.denomination LIKE ? OR m.code LIKE ? " +
                     "ORDER BY m.denomination LIMIT ? OFFSET ?";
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

    // ==================== COUNT BY KEYWORD (pour pagination) ====================
    @Override
    public int countByKeyword(String keyword) {
        String sql = "SELECT COUNT(*) FROM medicament " +
                     "WHERE denomination LIKE ? OR code LIKE ?";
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
    public Medicament findById(long id) {
        String sql = "SELECT m.*, f.nom AS fournisseur_nom " +
                     "FROM medicament m " +
                     "LEFT JOIN fournisseur f ON m.fournisseur_id = f.id " +
                     "WHERE m.id = ?";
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
    public void insert(Medicament m) {
        String sql = "INSERT INTO medicament (code, denomination, forme, dosage, " +
                     "stock_actuel, stock_minimum, prix_achat, prix_vente, " +
                     "date_peremption, fournisseur_id, sur_ordonnance) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getCode());
            ps.setString(2, m.getDenomination());
            ps.setString(3, m.getForme());
            ps.setString(4, m.getDosage());
            ps.setInt(5, m.getStockActuel());
            ps.setInt(6, m.getStockMinimum());
            ps.setBigDecimal(7, m.getPrixAchat());
            ps.setBigDecimal(8, m.getPrixVente());
            ps.setDate(9, m.getDatePeremption() != null ?
                       Date.valueOf(m.getDatePeremption()) : null);
            ps.setLong(10, m.getFournisseurId());
            ps.setBoolean(11, m.isSurOrdonnance());
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== UPDATE ====================
    @Override
    public void update(Medicament m) {
        String sql = "UPDATE medicament SET code=?, denomination=?, forme=?, dosage=?, " +
                     "stock_actuel=?, stock_minimum=?, prix_achat=?, prix_vente=?, " +
                     "date_peremption=?, fournisseur_id=?, sur_ordonnance=? " +
                     "WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getCode());
            ps.setString(2, m.getDenomination());
            ps.setString(3, m.getForme());
            ps.setString(4, m.getDosage());
            ps.setInt(5, m.getStockActuel());
            ps.setInt(6, m.getStockMinimum());
            ps.setBigDecimal(7, m.getPrixAchat());
            ps.setBigDecimal(8, m.getPrixVente());
            ps.setDate(9, m.getDatePeremption() != null ?
                       Date.valueOf(m.getDatePeremption()) : null);
            ps.setLong(10, m.getFournisseurId());
            ps.setBoolean(11, m.isSurOrdonnance());
            ps.setLong(12, m.getId());
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== DELETE ====================
    @Override
    public void delete(long id) {
        String sql = "DELETE FROM medicament WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }

    // ==================== STOCK CRITIQUE ====================
    @Override
    public List<Medicament> findStockCritique() {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT m.*, f.nom AS fournisseur_nom " +
                     "FROM medicament m " +
                     "LEFT JOIN fournisseur f ON m.fournisseur_id = f.id " +
                     "WHERE m.stock_actuel < m.stock_minimum " +
                     "ORDER BY m.stock_actuel ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) liste.add(mapResultSet(rs));

        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== PROCHES PÉREMPTION (30 jours) ====================
    @Override
    public List<Medicament> findProchesPeremption() {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT m.*, f.nom AS fournisseur_nom " +
                     "FROM medicament m " +
                     "LEFT JOIN fournisseur f ON m.fournisseur_id = f.id " +
                     "WHERE m.date_peremption IS NOT NULL " +
                     "AND m.date_peremption <= DATE_ADD(NOW(), INTERVAL 30 DAY) " +
                     "ORDER BY m.date_peremption ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) liste.add(mapResultSet(rs));

        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== TOP 10 PLUS VENDUS ====================
    @Override
    public List<Object[]> findTop10PlusVendus() {
        List<Object[]> liste = new ArrayList<>();
        String sql = "SELECT m.denomination, SUM(l.quantite) AS total_vendu " +
                     "FROM ligne_vente_pharma l " +
                     "JOIN medicament m ON l.medicament_id = m.id " +
                     "GROUP BY m.id, m.denomination " +
                     "ORDER BY total_vendu DESC LIMIT 10";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    rs.getString("denomination"),
                    rs.getInt("total_vendu")
                };
                liste.add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== VALEUR TOTALE DU STOCK ====================
    @Override
    public double getValeurTotaleStock() {
        String sql = "SELECT SUM(prix_vente * stock_actuel) AS valeur_stock FROM medicament";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getDouble("valeur_stock");

        } catch (SQLException e) { e.printStackTrace(); }
        return 0.0;
    }

    // ==================== MAPPING ResultSet → Medicament ====================
    private Medicament mapResultSet(ResultSet rs) throws SQLException {
        Medicament m = new Medicament();
        m.setId(rs.getLong("id"));
        m.setCode(rs.getString("code"));
        m.setDenomination(rs.getString("denomination"));
        m.setForme(rs.getString("forme"));
        m.setDosage(rs.getString("dosage"));
        m.setStockActuel(rs.getInt("stock_actuel"));
        m.setStockMinimum(rs.getInt("stock_minimum"));
        m.setPrixAchat(rs.getBigDecimal("prix_achat"));
        m.setPrixVente(rs.getBigDecimal("prix_vente"));

        Date datePeremption = rs.getDate("date_peremption");
        if (datePeremption != null)
            m.setDatePeremption(datePeremption.toLocalDate());

        m.setFournisseurId(rs.getLong("fournisseur_id"));
        m.setSurOrdonnance(rs.getBoolean("sur_ordonnance"));

        // Champ JOIN (peut être null si pas de JOIN)
        try { m.setFournisseurNom(rs.getString("fournisseur_nom")); }
        catch (SQLException ignored) {}

        return m;
    }
}