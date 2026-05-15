package filter;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class SecurityHeadersFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletResponse resp = (HttpServletResponse) response;

        // ====== En-têtes de sécurité obligatoires (cahier des charges) ======

        // Empêche le site d'être affiché dans une iframe → protection clickjacking
        resp.setHeader("X-Frame-Options", "DENY");

        // Empêche le navigateur de deviner le type de contenu
        resp.setHeader("X-Content-Type-Options", "nosniff");

        // Active la protection XSS du navigateur
        resp.setHeader("X-XSS-Protection", "1; mode=block");

        // Empêche la mise en cache des pages protégées
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}