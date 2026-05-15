package util; // ou ton package

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestBackend {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null) {
                System.out.println("✅ Connexion réussie à la base 'pharmacie_tp11' !");
                
                // Petit test pour lire une table au hasard (ex: une table 'medicaments')
                Statement stmt = conn.createStatement();
                // Remplace 'medicaments' par une table qui existe dans ta base
                ResultSet rs = stmt.executeQuery("SELECT DATABASE()"); 
                
                if (rs.next()) {
                    System.out.println("🚀 Backend connecté à : " + rs.getString(1));
                }
                
                DBConnection.closeConnection(conn);
            }
        } catch (Exception e) {
            System.err.println("❌ Échec du test backend : " + e.getMessage());
            e.printStackTrace();
        }
    }
}