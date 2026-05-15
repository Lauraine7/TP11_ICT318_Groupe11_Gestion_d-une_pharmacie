package servlet;

import dao.UtilisateurDAO;
import dao.impl.UtilisateurDAOImpl;
import model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class LoginServlet extends HttpServlet {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImpl();

    // ====== GET → afficher la page login ======
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Si déjà connecté → rediriger vers dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("utilisateur") != null) {
            resp.sendRedirect(req.getContextPath() + "/DashboardServlet");
            return;
        }

        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
           .forward(req, resp);
    }

    // ====== POST → vérifier les identifiants ======
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String login      = req.getParameter("login");
        String motDePasse = req.getParameter("mot_de_passe");

        // Validation basique
        if (login == null || login.trim().isEmpty()
         || motDePasse == null || motDePasse.trim().isEmpty()) {
            req.setAttribute("erreur", "Veuillez remplir tous les champs.");
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
               .forward(req, resp);
            return;
        }

        // Chercher l'utilisateur en base
        Utilisateur utilisateur = utilisateurDAO.findByLogin(login.trim());

        // Vérifier mot de passe avec BCrypt
        if (utilisateur != null
         && BCrypt.checkpw(motDePasse, utilisateur.getMotDePasse())) {

            // ✅ Connexion réussie → créer la session
            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateur", utilisateur);
            session.setAttribute("role", utilisateur.getRole());
            session.setAttribute("nom", utilisateur.getNom());
            session.setAttribute("userId", utilisateur.getId());
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            // Rediriger vers le dashboard
            resp.sendRedirect(req.getContextPath() + "/DashboardServlet");

        } else {
            // ❌ Mauvais identifiants
            req.setAttribute("erreur", "Login ou mot de passe incorrect.");
            req.setAttribute("loginSaisi", login); // pour re-remplir le champ
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
               .forward(req, resp);
        }
    }
}