package servlet;

import dao.MedicamentDAO;
import dao.VenteDAO;
import dao.impl.MedicamentDAOImpl;
import dao.impl.VenteDAOImpl;
import dao.FournisseurDAO;
import dao.impl.FournisseurDAOImpl;
import model.LigneVentePharma;
import model.Medicament;
import model.VentePharmacie;
import service.SMSService;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VenteServlet extends HttpServlet {

    private final VenteDAO      venteDAO      = new VenteDAOImpl();
    private final MedicamentDAO medicamentDAO = new MedicamentDAOImpl();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAOImpl();
    private final SMSService    smsService    = new SMSService();
    private static final int    PAGE_SIZE     = 10;

    // ====== GET ======
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "liste";

        switch (action) {
            case "nouvelle": afficherNouvelleVente(req, resp); break;
            case "liste":    afficherListe(req, resp); break;
            case "detail":   afficherDetail(req, resp); break;
            default:         afficherListe(req, resp); break;
        }
    }

    // ====== POST ======
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "";

        switch (action) {
            case "creer": creerVente(req, resp); break;
            default:      afficherListe(req, resp); break;
        }
    }

    // ==================== FORMULAIRE NOUVELLE VENTE ====================
    private void afficherNouvelleVente(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Charger tous les médicaments pour le select
        req.setAttribute("listeMedicaments", medicamentDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/vente/nouvelle_vente.jsp")
           .forward(req, resp);
    }

    // ==================== CRÉER UNE VENTE ====================
    private void creerVente(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            // 1. Récupérer les infos de l'entête vente
            HttpSession session  = req.getSession(false);
            Long pharmacienId    = (Long) session.getAttribute("userId");
            String patientNom    = req.getParameter("patient_nom");
            String medecinNom    = req.getParameter("medecin_nom");

            // 2. Récupérer les lignes de vente
            // Le formulaire envoie : medicament_id[], quantite[], prix_unitaire[]
            String[] medicamentIds  = req.getParameterValues("medicament_id[]");
            String[] quantites      = req.getParameterValues("quantite[]");
            String[] prixUnitaires  = req.getParameterValues("prix_unitaire[]");

            if (medicamentIds == null || medicamentIds.length == 0) {
                req.setAttribute("erreur", "Veuillez ajouter au moins un médicament.");
                req.setAttribute("listeMedicaments", medicamentDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/vente/nouvelle_vente.jsp")
                   .forward(req, resp);
                return;
            }

            // 3. Construire les lignes + calculer le total
            List<LigneVentePharma> lignes = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;

            for (int i = 0; i < medicamentIds.length; i++) {
                LigneVentePharma ligne = new LigneVentePharma();
                ligne.setMedicamentId(Long.parseLong(medicamentIds[i]));
                ligne.setQuantite(Integer.parseInt(quantites[i]));
                ligne.setPrixUnitaire(new BigDecimal(prixUnitaires[i]));
                total = total.add(ligne.getSousTotal());
                lignes.add(ligne);
            }

            // 4. Construire la vente
            VentePharmacie vente = new VentePharmacie();
            vente.setPharmacienId(pharmacienId);
            vente.setPatientNom(patientNom);
            vente.setMedecinNom(medecinNom);
            vente.setTotalFcfa(total);
            vente.setNumeroFacture(venteDAO.genererNumeroFacture());

            // 5. Enregistrer en base (transaction)
            venteDAO.creerVente(vente, lignes);

            // 6. Vérifier les stocks après vente → envoyer SMS si rupture
            for (LigneVentePharma ligne : lignes) {
                Medicament m = medicamentDAO.findById(ligne.getMedicamentId());
                if (m != null && m.isStockCritique()) {
                    // Récupérer le fournisseur
                    if (m.getFournisseurId() != null) {
                        var fournisseur = fournisseurDAO.findById(m.getFournisseurId());
                        if (fournisseur != null) {
                            smsService.envoyerAlerteRupture(m, fournisseur);
                        }
                    }
                }
            }

            // 7. Rediriger vers la liste avec succès
            resp.sendRedirect(req.getContextPath()
                + "/VenteServlet?action=liste&success=Vente enregistrée : "
                + vente.getNumeroFacture());

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("erreur", "Erreur lors de la création de la vente : " + e.getMessage());
            req.setAttribute("listeMedicaments", medicamentDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/vente/nouvelle_vente.jsp")
               .forward(req, resp);
        }
    }

    // ==================== LISTE DES VENTES ====================
    private void afficherListe(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); }
        catch (Exception ignored) {}

        int offset     = (page - 1) * PAGE_SIZE;
        int total      = venteDAO.countAll();
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);

        if (req.getParameter("success") != null)
            req.setAttribute("success", req.getParameter("success"));
        if (req.getParameter("erreur") != null)
            req.setAttribute("erreur", req.getParameter("erreur"));

        req.setAttribute("listeVentes",  venteDAO.findAll(PAGE_SIZE, offset));
        req.setAttribute("pageActuelle", page);
        req.setAttribute("totalPages",   totalPages);
        req.setAttribute("total",        total);

        req.getRequestDispatcher("/WEB-INF/views/vente/liste_ventes.jsp")
           .forward(req, resp);
    }

    // ==================== DÉTAIL D'UNE VENTE ====================
    private void afficherDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            long id = Long.parseLong(req.getParameter("id"));
            VentePharmacie vente  = venteDAO.findById(id);
            var lignes            = venteDAO.findLignesByVenteId(id);

            req.setAttribute("vente",  vente);
            req.setAttribute("lignes", lignes);
            req.getRequestDispatcher("/WEB-INF/views/vente/detail_vente.jsp")
               .forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/VenteServlet?action=liste");
        }
    }
}