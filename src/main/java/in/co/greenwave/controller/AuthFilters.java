package in.co.greenwave.controller;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("*.xhtml")
public class AuthFilters  implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String ctx = req.getContextPath();

        // allow login page & JSF resources
        if (uri.endsWith("Login.xhtml") ||
            uri.contains("javax.faces.resource")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean loggedIn = false;

        if (session != null) {
            Object flag = session.getAttribute("LOGGED_IN");
            loggedIn = flag != null && (Boolean) flag;
        }

        if (loggedIn) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(ctx + "/Login.xhtml");
        }
    }
}
