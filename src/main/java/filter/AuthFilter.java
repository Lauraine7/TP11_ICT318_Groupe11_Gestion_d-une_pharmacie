package filter;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();

        // ====== URLs accessibles SANS être connecté ======
        boolean estPublique = uri.endsWith("LoginServlet")
                           || uri.endsWith("login.jsp")
                           || uri.contains("/css/")
                           || uri.contains("/images/");

        if (estPublique) {
            chain.doFilter(request, response); // laisser passer
            return;
        }

        // ====== Vérifier la session ======
        HttpSession session = req.getSession(false);
        boolean connecte = (session != null && session.getAttribute("utilisateur") != null);

        if (connecte) {
            chain.doFilter(request, response); // utilisateur connecté → continuer
        } else {
            resp.sendRedirect(req.getContextPath() + "/LoginServlet"); // sinon → login
        }
    }

    @Override
    public void destroy() {}
}