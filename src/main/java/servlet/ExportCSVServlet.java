package servlet;

import dao.MedicamentDAO;
import dao.impl.MedicamentDAOImpl;
import model.Medicament;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.util.List;

public class ExportCSVServlet extends HttpServlet {

    private final MedicamentDAO medicamentDAO = new MedicamentDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // ====== En-têtes HTTP pour le téléchargement ======
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition",
            "attachment; filename=\"medicaments_pharmacie.csv\"");

        // ====== Écriture du CSV ======
        PrintWriter pw = resp.getWriter();

        // En-tête colonnes
        pw.println("Code,Denomination,Forme,Dosage,Stock Actuel,"
                 + "Stock Minimum,Prix Achat (FCFA),Prix Vente (FCFA),"
                 + "Date Peremption,Fournisseur,Sur Ordonnance,Statut Stock");

        // Lignes de données
        List<Medicament> liste = medicamentDAO.findAll();
        for (Medicament m : liste) {
            pw.println(
                csvEchapper(m.getCode())                              + "," +
                csvEchapper(m.getDenomination())                      + "," +
                csvEchapper(m.getForme())                             + "," +
                csvEchapper(m.getDosage())                            + "," +
                m.getStockActuel()                                    + "," +
                m.getStockMinimum()                                   + "," +
                (m.getPrixAchat()  != null ? m.getPrixAchat()  : "") + "," +
                (m.getPrixVente()  != null ? m.getPrixVente()  : "") + "," +
                (m.getDatePeremption() != null ? m.getDatePeremption() : "") + "," +
                csvEchapper(m.getFournisseurNom() != null ? m.getFournisseurNom() : "") + "," +
                (m.isSurOrdonnance() ? "Oui" : "Non")                + "," +
                (m.isStockCritique() ? "CRITIQUE" : "OK")
            );
        }

        pw.flush();
    }

    // ====== Échapper les virgules et guillemets dans le CSV ======
    private String csvEchapper(String valeur) {
        if (valeur == null) return "";
        if (valeur.contains(",") || valeur.contains("\"") || valeur.contains("\n")) {
            valeur = valeur.replace("\"", "\"\"");
            return "\"" + valeur + "\"";
        }
        return valeur;
    }
}