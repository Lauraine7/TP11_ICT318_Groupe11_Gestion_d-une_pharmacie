package filter;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class RoleFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/LoginServlet");
            return;
        }

        String role = (String) session.getAttribute("role");
        String uri  = req.getRequestURI();
        String action = req.getParameter("action");

        boolean autorise = verifierAcces(uri, action, role);

        if (autorise) {
            chain.doFilter(request, response);
        } else {
            // Rediriger vers page accès refusé
            req.setAttribute("messageErreur",
                "Accès refusé. Votre rôle (" + role + ") ne permet pas d'accéder à cette page.");
            req.getRequestDispatcher("/WEB-INF/views/auth/acces_refuse.jsp")
               .forward(req, resp);
        }
    }

    // ====== Règles d'accès par URL et rôle ======
    private boolean verifierAcces(String uri, String action, String role) {

        if (role == null) return false;

        // Dashboard → tous les rôles
        if (uri.contains("DashboardServlet")) {
            return true;
        }

        // Médicaments → ADMIN et PHARMACIEN
        if (uri.contains("MedicamentServlet")) {
            if ("ADMIN".equals(role) || "PHARMACIEN".equals(role)) return true;
            // CAISSIER peut seulement voir la liste
            if ("CAISSIER".equals(role) && ("liste".equals(action) || action == null)) return true;
            return false;
        }

        // Fournisseurs → ADMIN seulement
        if (uri.contains("FournisseurServlet")) {
            return "ADMIN".equals(role);
        }

        // Ventes → tous les rôles
        if (uri.contains("VenteServlet")) {
            return true;
        }

        // PDF → tous les rôles
        if (uri.contains("PDFServlet")) {
            return true;
        }

        // Export CSV → ADMIN et PHARMACIEN
        if (uri.contains("ExportCSVServlet")) {
            return "ADMIN".equals(role) || "PHARMACIEN".equals(role);
        }

        // Par défaut : autoriser
        return true;
    }

    @Override
    public void destroy() {}
}