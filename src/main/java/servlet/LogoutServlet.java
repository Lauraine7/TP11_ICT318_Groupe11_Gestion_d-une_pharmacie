package servlet;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Invalider la session
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Rediriger vers la page de login avec message
        resp.sendRedirect(req.getContextPath() + "/LoginServlet?deconnecte=true");
    }
}