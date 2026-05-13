package com.pharmacie.dao;

import com.pharmacie.model.Medicament;
import com.pharmacie.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    // 🔵 Lister tous les médicaments
    public List<Medicament> listerTous() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicaments";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(extraireResultat(rs));
            }
        }
        return liste;
    }

    // 🟢 Ajouter un médicament
    public void ajouter(Medicament m) throws SQLException {
        String sql = "INSERT INTO medicaments (nom, description, prix, quantite, categorie) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrix());
            ps.setInt(4, m.getQuantite());
            ps.setString(5, m.getCategorie());
            ps.executeUpdate();
        }
    }

    // 🟡 Modifier un médicament
    public void modifier(Medicament m) throws SQLException {
        String sql = "UPDATE medicaments SET nom=?, description=?, prix=?, " +
                     "quantite=?, categorie=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrix());
            ps.setInt(4, m.getQuantite());
            ps.setString(5, m.getCategorie());
            ps.setInt(6, m.getId());
            ps.executeUpdate();
        }
    }

    // 🔴 Supprimer un médicament
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM medicaments WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // 🔍 Trouver par ID
    public Medicament trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM medicaments WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return extraireResultat(rs);
        }
        return null;
    }

    // Utilitaire
    private Medicament extraireResultat(ResultSet rs) throws SQLException {
        return new Medicament(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getDouble("prix"),
            rs.getInt("quantite"),
            rs.getString("categorie")
        );
    }
}