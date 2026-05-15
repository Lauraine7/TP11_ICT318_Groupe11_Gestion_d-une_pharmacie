package servlet;

import dao.MedicamentDAO;
import dao.VenteDAO;
import dao.impl.MedicamentDAOImpl;
import dao.impl.VenteDAOImpl;
import model.LigneVentePharma;
import model.Medicament;
import model.VentePharmacie;
import pdf.BonCommandePDFGenerator;
import pdf.FacturePDFGenerator;
import pdf.InventairePDFGenerator;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class PDFServlet extends HttpServlet {

    private final VenteDAO      venteDAO      = new VenteDAOImpl();
    private final MedicamentDAO medicamentDAO = new MedicamentDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String type = req.getParameter("type");
        if (type == null) type = "";

        resp.setContentType("application/pdf");

        if ("facture".equals(type)) {
            long id = Long.parseLong(req.getParameter("id"));
            VentePharmacie vente = venteDAO.findById(id);
            List<LigneVentePharma> lignes = venteDAO.findLignesByVenteId(id);
            resp.setHeader("Content-Disposition",
                "inline; filename=\"facture_" + vente.getNumeroFacture() + ".pdf\"");
            new FacturePDFGenerator().generer(vente, lignes, resp.getOutputStream());

        } else if ("boncommande".equals(type)) {
            List<Medicament> aCommander = medicamentDAO.findStockCritique();
            resp.setHeader("Content-Disposition",
                "inline; filename=\"bon_commande.pdf\"");
            new BonCommandePDFGenerator().generer(aCommander, resp.getOutputStream());

        } else if ("inventaire".equals(type)) {
            List<Medicament> tous = medicamentDAO.findAll();
            double valeurTotale  = medicamentDAO.getValeurTotaleStock();
            resp.setHeader("Content-Disposition",
                "inline; filename=\"inventaire_mensuel.pdf\"");
            new InventairePDFGenerator().generer(tous, valeurTotale, resp.getOutputStream());

        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                "Type de PDF inconnu : " + type);
        }
    }
}