package dao.impl;

import dao.VenteDAO;
import model.LigneVentePharma;
import model.VentePharmacie;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VenteDAOImpl implements VenteDAO {

    // ==================== CRÉER VENTE (TRANSACTION) ====================
    @Override
    public void creerVente(VentePharmacie vente, List<LigneVentePharma> lignes) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // début transaction

            // 1. Insérer la vente
            String sqlVente = "INSERT INTO vente_pharmacie " +
                              "(pharmacien_id, date_heure, patient_nom, medecin_nom, " +
                              "total_fcfa, numero_facture) VALUES (?, ?, ?, ?, ?, ?)";

            long venteId;
            try (PreparedStatement ps = conn.prepareStatement(sqlVente, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, vente.getPharmacienId());
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(3, vente.getPatientNom());
                ps.setString(4, vente.getMedecinNom());
                ps.setBigDecimal(5, vente.getTotalFcfa());
                ps.setString(6, vente.getNumeroFacture());
                ps.executeUpdate();

                // Récupérer l'ID généré
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    venteId = rs.getLong(1);
                    vente.setId(venteId);
                }
            }

            // 2. Insérer chaque ligne de vente
            String sqlLigne = "INSERT INTO ligne_vente_pharma " +
                              "(vente_id, medicament_id, quantite, prix_unitaire) " +
                              "VALUES (?, ?, ?, ?)";

            // 3. Mettre à jour le stock de chaque médicament
            String sqlStock = "UPDATE medicament SET stock_actuel = stock_actuel - ? " +
                              "WHERE id = ?";

            for (LigneVentePharma ligne : lignes) {
                // Insérer la ligne
                try (PreparedStatement ps = conn.prepareStatement(sqlLigne)) {
                    ps.setLong(1, venteId);
                    ps.setLong(2, ligne.getMedicamentId());
                    ps.setInt(3, ligne.getQuantite());
                    ps.setBigDecimal(4, ligne.getPrixUnitaire());
                    ps.executeUpdate();
                }

                // Décrémenter le stock
                try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                    ps.setInt(1, ligne.getQuantite());
                    ps.setLong(2, ligne.getMedicamentId());
                    ps.executeUpdate();
                }
            }

            conn.commit(); // valider la transaction

        } catch (SQLException e) {
            // Annuler en cas d'erreur
            if (conn != null) {
                try { conn.rollback(); }
                catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // ==================== FIND ALL (paginé) ====================
    @Override
    public List<VentePharmacie> findAll(int limit, int offset) {
        List<VentePharmacie> liste = new ArrayList<>();
        String sql = "SELECT v.*, u.nom AS pharmacien_nom " +
                     "FROM vente_pharmacie v " +
                     "JOIN utilisateur u ON v.pharmacien_id = u.id " +
                     "ORDER BY v.date_heure DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapResultSet(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== COUNT ALL ====================
    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM vente_pharmacie";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ==================== FIND BY ID ====================
    @Override
    public VentePharmacie findById(long id) {
        String sql = "SELECT v.*, u.nom AS pharmacien_nom " +
                     "FROM vente_pharmacie v " +
                     "JOIN utilisateur u ON v.pharmacien_id = u.id " +
                     "WHERE v.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSet(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ==================== FIND LIGNES BY VENTE ID ====================
    @Override
    public List<LigneVentePharma> findLignesByVenteId(long venteId) {
        List<LigneVentePharma> lignes = new ArrayList<>();
        String sql = "SELECT l.*, m.denomination AS medicament_nom " +
                     "FROM ligne_vente_pharma l " +
                     "JOIN medicament m ON l.medicament_id = m.id " +
                     "WHERE l.vente_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, venteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneVentePharma l = new LigneVentePharma();
                    l.setId(rs.getLong("id"));
                    l.setVenteId(rs.getLong("vente_id"));
                    l.setMedicamentId(rs.getLong("medicament_id"));
                    l.setMedicamentNom(rs.getString("medicament_nom"));
                    l.setQuantite(rs.getInt("quantite"));
                    l.setPrixUnitaire(rs.getBigDecimal("prix_unitaire"));
                    lignes.add(l);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lignes;
    }

    // ==================== CA HEBDOMADAIRE ====================
    @Override
    public List<Object[]> getCAHebdomadaire() {
        List<Object[]> liste = new ArrayList<>();
        String sql = "SELECT WEEK(date_heure) AS semaine, " +
                     "SUM(total_fcfa) AS ca, " +
                     "COUNT(*) AS nb_ventes " +
                     "FROM vente_pharmacie " +
                     "GROUP BY WEEK(date_heure) " +
                     "ORDER BY semaine DESC LIMIT 10";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = {
                    "Semaine " + rs.getInt("semaine"),
                    rs.getBigDecimal("ca"),
                    rs.getInt("nb_ventes")
                };
                liste.add(row);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // ==================== GÉNÉRER NUMÉRO FACTURE ====================
    @Override
    public String genererNumeroFacture() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sql = "SELECT COUNT(*) FROM vente_pharmacie " +
                     "WHERE DATE(date_heure) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return String.format("FACT-%s-%04d", date, count);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return "FACT-" + date + "-0001";
    }

    // ==================== MAPPING ResultSet → VentePharmacie ====================
    private VentePharmacie mapResultSet(ResultSet rs) throws SQLException {
        VentePharmacie v = new VentePharmacie();
        v.setId(rs.getLong("id"));
        v.setPharmacienId(rs.getLong("pharmacien_id"));
        v.setDateHeure(rs.getTimestamp("date_heure").toLocalDateTime());
        v.setPatientNom(rs.getString("patient_nom"));
        v.setMedecinNom(rs.getString("medecin_nom"));
        v.setTotalFcfa(rs.getBigDecimal("total_fcfa"));
        v.setNumeroFacture(rs.getString("numero_facture"));

        try { v.setPharmacienNom(rs.getString("pharmacien_nom")); }
        catch (SQLException ignored) {}

        return v;
    }
}