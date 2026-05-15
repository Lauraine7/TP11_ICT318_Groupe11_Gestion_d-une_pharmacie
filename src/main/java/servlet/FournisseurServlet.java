package servlet;

import dao.FournisseurDAO;
import dao.impl.FournisseurDAOImpl;
import model.Fournisseur;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

public class FournisseurServlet extends HttpServlet {

    private final FournisseurDAO fournisseurDAO = new FournisseurDAOImpl();
    private static final int PAGE_SIZE = 10;

    // ====== GET ======
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "liste";

        if ("liste".equals(action)) {
            afficherListe(req, resp);
        } else if ("formulaire".equals(action)) {
            afficherFormulaire(req, resp);
        } else if ("supprimer".equals(action)) {
            supprimer(req, resp);
        } else {
            afficherListe(req, resp);
        }
    }

    // ====== POST ======
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if (action == null) action = "";

        if ("inserer".equals(action)) {
            inserer(req, resp);
        } else if ("modifier".equals(action)) {
            modifier(req, resp);
        } else {
            afficherListe(req, resp);
        }
    }

    // ==================== LISTE + RECHERCHE + PAGINATION ====================
    private void afficherListe(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";

        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); }
        catch (Exception ignored) {}

        int offset     = (page - 1) * PAGE_SIZE;
        List<Fournisseur> liste = fournisseurDAO.findByKeyword(keyword, PAGE_SIZE, offset);
        int total      = fournisseurDAO.countByKeyword(keyword);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        if (totalPages == 0) totalPages = 1;

        if (req.getParameter("success") != null)
            req.setAttribute("success", req.getParameter("success"));
        if (req.getParameter("erreur") != null)
            req.setAttribute("erreur", req.getParameter("erreur"));

        req.setAttribute("listeFournisseurs", liste);
        req.setAttribute("pageActuelle", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("keyword", keyword);
        req.setAttribute("total", total);

        req.getRequestDispatcher("/WEB-INF/views/fournisseur/liste.jsp")
           .forward(req, resp);
    }

    // ==================== FORMULAIRE AJOUT / MODIFICATION ====================
    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            Fournisseur f = fournisseurDAO.findById(Long.parseLong(idParam));
            req.setAttribute("fournisseur", f);
        }

        req.getRequestDispatcher("/WEB-INF/views/fournisseur/formulaire.jsp")
           .forward(req, resp);
    }

    // ==================== INSÉRER ====================
    private void inserer(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            Fournisseur f = extraireFournisseur(req);
            fournisseurDAO.insert(f);
            resp.sendRedirect(req.getContextPath()
                + "/FournisseurServlet?action=liste&success=Fournisseur ajoute avec succes");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath()
                + "/FournisseurServlet?action=liste&erreur=Erreur lors de l'ajout");
        }
    }

    // ==================== MODIFIER ====================
    private void modifier(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            Fournisseur f = extraireFournisseur(req);
            f.setId(Long.parseLong(req.getParameter("id")));
            fournisseurDAO.update(f);
            resp.sendRedirect(req.getContextPath()
                + "/FournisseurServlet?action=liste&success=Fournisseur modifie avec succes");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath()
                + "/FournisseurServlet?action=liste&erreur=Erreur lors de la modification");
        }
    }

    // ==================== SUPPRIMER ====================
    private void supprimer(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {
            long id = Long.parseLong(req.getParameter("id"));
            fournisseurDAO.delete(id);
            resp.sendRedirect(req.getContextPath()
                + "/FournisseurServlet?action=liste&success=Fournisseur supprime");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath()
                + "/FournisseurServlet?action=liste&erreur=Impossible de supprimer (medicaments lies ?)");
        }
    }

    // ==================== EXTRAIRE FOURNISSEUR DU FORMULAIRE ====================
    private Fournisseur extraireFournisseur(HttpServletRequest req) {
        Fournisseur f = new Fournisseur();
        f.setNom(req.getParameter("nom"));
        f.setTelephone(req.getParameter("telephone"));
        f.setEmail(req.getParameter("email"));
        String delai = req.getParameter("delai_livraison_jours");
        f.setDelaiLivraisonJours(
            (delai != null && !delai.isEmpty()) ? Integer.parseInt(delai) : 5
        );
        return f;
    }
}