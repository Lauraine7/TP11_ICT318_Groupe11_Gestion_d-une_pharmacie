package servlet;

import dao.MedicamentDAO;
import dao.FournisseurDAO;
import dao.impl.MedicamentDAOImpl;
import dao.impl.FournisseurDAOImpl;
import model.Medicament;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MedicamentServlet extends HttpServlet {

    private final MedicamentDAO medicamentDAO = new MedicamentDAOImpl();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAOImpl();
    private static final int PAGE_SIZE = 10;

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

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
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

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("keyword");
        if (keyword == null) keyword = "";
        int page = 1;
        try { page = Integer.parseInt(req.getParameter("page")); } catch (Exception ignored) {}
        int offset = (page - 1) * PAGE_SIZE;
        List<Medicament> liste = medicamentDAO.findByKeyword(keyword, PAGE_SIZE, offset);
        int total      = medicamentDAO.countByKeyword(keyword);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        if (req.getParameter("success") != null)
            req.setAttribute("success", req.getParameter("success"));
        if (req.getParameter("erreur") != null)
            req.setAttribute("erreur", req.getParameter("erreur"));
        req.setAttribute("listeMedicaments", liste);
        req.setAttribute("pageActuelle", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("keyword", keyword);
        req.setAttribute("total", total);
        req.getRequestDispatcher("/WEB-INF/views/medicament/liste.jsp").forward(req, resp);
    }

    private void afficherFormulaire(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            Medicament m = medicamentDAO.findById(Long.parseLong(idParam));
            req.setAttribute("medicament", m);
        }
        req.setAttribute("listeFournisseurs", fournisseurDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/medicament/formulaire.jsp").forward(req, resp);
    }

    private void inserer(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Medicament m = extraireMedicament(req);
            medicamentDAO.insert(m);
            resp.sendRedirect(req.getContextPath()
                + "/MedicamentServlet?action=liste&success=Medicament ajoute avec succes");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("erreur", "Erreur lors de l'ajout : " + e.getMessage());
            req.setAttribute("listeFournisseurs", fournisseurDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/medicament/formulaire.jsp").forward(req, resp);
        }
    }

    private void modifier(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            Medicament m = extraireMedicament(req);
            m.setId(Long.parseLong(req.getParameter("id")));
            medicamentDAO.update(m);
            resp.sendRedirect(req.getContextPath()
                + "/MedicamentServlet?action=liste&success=Medicament modifie avec succes");
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("erreur", "Erreur lors de la modification : " + e.getMessage());
            req.setAttribute("listeFournisseurs", fournisseurDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/medicament/formulaire.jsp").forward(req, resp);
        }
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            long id = Long.parseLong(req.getParameter("id"));
            medicamentDAO.delete(id);
            resp.sendRedirect(req.getContextPath()
                + "/MedicamentServlet?action=liste&success=Medicament supprime");
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath()
                + "/MedicamentServlet?action=liste&erreur=Erreur lors de la suppression");
        }
    }

    private Medicament extraireMedicament(HttpServletRequest req) throws Exception {
        Medicament m = new Medicament();
        if (ServletFileUpload.isMultipartContent(req)) {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            List<FileItem> items = upload.parseRequest(req);
            for (FileItem item : items) {
                if (item.isFormField()) {
                    remplirChamp(m, item.getFieldName(), item.getString("UTF-8"));
                } else if (item.getSize() > 0) {
                    String uploadDir = getServletContext().getRealPath("/uploads/");
                    new File(uploadDir).mkdirs();
                    String fileName = System.currentTimeMillis() + "_" + item.getName();
                    item.write(new File(uploadDir + File.separator + fileName));
                }
            }
        } else {
            remplirChamp(m, "code",            req.getParameter("code"));
            remplirChamp(m, "denomination",    req.getParameter("denomination"));
            remplirChamp(m, "forme",           req.getParameter("forme"));
            remplirChamp(m, "dosage",          req.getParameter("dosage"));
            remplirChamp(m, "stock_actuel",    req.getParameter("stock_actuel"));
            remplirChamp(m, "stock_minimum",   req.getParameter("stock_minimum"));
            remplirChamp(m, "prix_achat",      req.getParameter("prix_achat"));
            remplirChamp(m, "prix_vente",      req.getParameter("prix_vente"));
            remplirChamp(m, "date_peremption", req.getParameter("date_peremption"));
            remplirChamp(m, "fournisseur_id",  req.getParameter("fournisseur_id"));
            remplirChamp(m, "sur_ordonnance",  req.getParameter("sur_ordonnance"));
        }
        return m;
    }

    private void remplirChamp(Medicament m, String champ, String valeur) {
        if (valeur == null) return;
        if ("code".equals(champ)) { m.setCode(valeur); }
        else if ("denomination".equals(champ)) { m.setDenomination(valeur); }
        else if ("forme".equals(champ)) { m.setForme(valeur); }
        else if ("dosage".equals(champ)) { m.setDosage(valeur); }
        else if ("stock_actuel".equals(champ)) { m.setStockActuel(valeur.isEmpty() ? 0 : Integer.parseInt(valeur)); }
        else if ("stock_minimum".equals(champ)) { m.setStockMinimum(valeur.isEmpty() ? 10 : Integer.parseInt(valeur)); }
        else if ("prix_achat".equals(champ)) { m.setPrixAchat(valeur.isEmpty() ? BigDecimal.ZERO : new BigDecimal(valeur)); }
        else if ("prix_vente".equals(champ)) { m.setPrixVente(valeur.isEmpty() ? BigDecimal.ZERO : new BigDecimal(valeur)); }
        else if ("date_peremption".equals(champ)) { if (!valeur.isEmpty()) m.setDatePeremption(LocalDate.parse(valeur)); }
        else if ("fournisseur_id".equals(champ)) { if (!valeur.isEmpty()) m.setFournisseurId(Long.parseLong(valeur)); }
        else if ("sur_ordonnance".equals(champ)) { m.setSurOrdonnance("on".equals(valeur) || "true".equals(valeur)); }
    }
}