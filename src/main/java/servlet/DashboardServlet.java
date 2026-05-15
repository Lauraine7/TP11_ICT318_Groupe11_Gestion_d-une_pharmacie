package servlet;

import dao.MedicamentDAO;
import dao.VenteDAO;
import dao.impl.MedicamentDAOImpl;
import dao.impl.VenteDAOImpl;
import model.Medicament;
import service.SMSService;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class DashboardServlet extends HttpServlet {

    private final MedicamentDAO medicamentDAO = new MedicamentDAOImpl();
    private final VenteDAO      venteDAO      = new VenteDAOImpl();
    private final SMSService    smsService    = new SMSService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // ====== 1. Médicaments en rupture de stock ======
        List<Medicament> ruptureList = medicamentDAO.findStockCritique();
        req.setAttribute("ruptureList",  ruptureList);
        req.setAttribute("nbRuptures",   ruptureList.size());

        // ====== 2. Médicaments proches péremption (30 jours) ======
        List<Medicament> peremptionList = medicamentDAO.findProchesPeremption();
        req.setAttribute("peremptionList",       peremptionList);
        req.setAttribute("nbProchesPeremption",  peremptionList.size());

        // ====== 3. Envoyer SMS alerte péremption automatiquement ======
        for (Medicament m : peremptionList) {
            smsService.envoyerAlertePeremption(m);
        }

        // ====== 4. Valeur totale du stock ======
        double valeurStock = medicamentDAO.getValeurTotaleStock();
        req.setAttribute("valeurStock", String.format("%.0f", valeurStock));

        // ====== 5. Top 10 médicaments les plus vendus ======
        req.setAttribute("top10", medicamentDAO.findTop10PlusVendus());

        // ====== 6. CA hebdomadaire ======
        req.setAttribute("caHebdo", venteDAO.getCAHebdomadaire());

        // ====== 7. Nombre total de ventes du jour ======
        req.setAttribute("totalVentes", venteDAO.countAll());

        // ====== Forward vers dashboard.jsp ======
        req.getRequestDispatcher("/WEB-INF/views/dashboard/dashboard.jsp")
           .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}