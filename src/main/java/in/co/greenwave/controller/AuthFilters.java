package in.co.greenwave.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter("*.xhtml")
public class AuthFilters implements Filter {

    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String ctx = req.getContextPath();

        // Allow login page, access denied page, and JSF resources
        if (uri.endsWith("Login.xhtml")
                || uri.endsWith("AccessDenied.xhtml")
                || uri.contains("javax.faces.resource")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        if (session == null) {
            res.sendRedirect(ctx + "/Login.xhtml");
            return;
        }

        Object flag = session.getAttribute("LOGGED_IN");
        String role = (String) session.getAttribute("ROLE");
        List<String> permissions = (List<String>) session.getAttribute("PERMISSIONS");

        boolean loggedIn = flag != null && (Boolean) flag;

        if (!loggedIn) {
            res.sendRedirect(ctx + "/Login.xhtml");
            return;
        }

        // Admin can access everything
        if ("ADMIN".equalsIgnoreCase(role)) {
            chain.doFilter(request, response);
            return;
        }

        // For normal users, check page permission
        String pageName = extractPageName(uri);

        // If page is unknown, allow it or block it based on your choice.
        // For now allowing unknown pages.
        if (pageName == null) {
            chain.doFilter(request, response);
            return;
        }

        if (permissions != null && permissions.contains(pageName)) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(ctx + "/AccessDenied.xhtml");
        }
    }

    private String extractPageName(String uri) {

        if (uri.endsWith("LocationMaster.xhtml")) return "LocationMaster";
        if (uri.endsWith("PathMaster.xhtml")) return "PathMaster";
        if (uri.endsWith("TagRegister.xhtml")) return "TagRegister";
        if (uri.endsWith("CameraConfig.xhtml")) return "CameraConfig";
        if (uri.endsWith("CardAllocation.xhtml")) return "CardAllocation";
        if (uri.endsWith("ReaderDetails.xhtml")) return "ReaderDetails";
        if (uri.endsWith("DashBoard.xhtml")) return "DashBoard";
        if (uri.endsWith("UserManagement.xhtml")) return "UserManagement";
        if (uri.endsWith("AdminDashboard.xhtml")) return "AdminDashboard";

        return null;
    }
}