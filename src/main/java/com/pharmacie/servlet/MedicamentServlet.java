package com.pharmacie.servlet;

import com.pharmacie.dao.MedicamentDAO;
import com.pharmacie.model.Medicament;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/medicaments")
public class MedicamentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private MedicamentDAO dao;

    @Override
    public void init() throws ServletException {
        dao = new MedicamentDAO();
    }

    // ===================== GET =====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "lister";

        try {
            switch (action) {

                case "lister":
                    lister(request, response);
                    break;

                case "formulaire":
                    afficherFormulaire(request, response);
                    break;

                case "supprimer":
                    supprimer(request, response);
                    break;

                default:
                    lister(request, response);
                    break;
            }

        } catch (SQLException e) {
            throw new ServletException("Erreur base de données : " + e.getMessage(), e);
        }
    }

    // ===================== POST =====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("ajouter".equals(action)) {
                ajouter(request, response);
            } else if ("modifier".equals(action)) {
                modifier(request, response);
            } else {
                lister(request, response);
            }

        } catch (SQLException e) {
            throw new ServletException("Erreur base de données : " + e.getMessage(), e);
        }
    }

    // ===================== MÉTHODES PRIVÉES =====================

    // 🔵 Lister tous les médicaments
    private void lister(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        List<Medicament> liste = dao.listerTous();
        request.setAttribute("medicaments", liste);
        request.getRequestDispatcher("/views/medicaments.jsp")
               .forward(request, response);
    }

    // 🟢 Afficher le formulaire (ajout ou modification)
    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        String idParam = request.getParameter("id");

        if (idParam != null && !idParam.isEmpty()) {
            // Mode modification → on charge le médicament existant
            int id = Integer.parseInt(idParam);
            Medicament medicament = dao.trouverParId(id);
            request.setAttribute("medicament", medicament);
        }
        // Si pas d'id → mode ajout, medicament reste null

        request.getRequestDispatcher("/views/ajouterMedicament.jsp")
               .forward(request, response);
    }

    // 🟡 Ajouter un médicament
    private void ajouter(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        Medicament m = construireMedicament(request);
        dao.ajouter(m);
        response.sendRedirect(request.getContextPath() + "/medicaments");
    }

    // 🟠 Modifier un médicament
    private void modifier(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        Medicament m = construireMedicament(request);

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            m.setId(Integer.parseInt(idParam));
        }

        dao.modifier(m);
        response.sendRedirect(request.getContextPath() + "/medicaments");
    }

    // 🔴 Supprimer un médicament
    private void supprimer(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            int id = Integer.parseInt(idParam);
            dao.supprimer(id);
        }
        response.sendRedirect(request.getContextPath() + "/medicaments");
    }

    // 🔧 Utilitaire — construit un objet Medicament depuis le formulaire
    private Medicament construireMedicament(HttpServletRequest request) {
        Medicament m = new Medicament();

        m.setNom(request.getParameter("nom"));
        m.setDescription(request.getParameter("description"));
        m.setCategorie(request.getParameter("categorie"));

        String prixParam = request.getParameter("prix");
        if (prixParam != null && !prixParam.isEmpty()) {
            m.setPrix(Double.parseDouble(prixParam));
        }

        String quantiteParam = request.getParameter("quantite");
        if (quantiteParam != null && !quantiteParam.isEmpty()) {
            m.setQuantite(Integer.parseInt(quantiteParam));
        }

        return m;
    }
}