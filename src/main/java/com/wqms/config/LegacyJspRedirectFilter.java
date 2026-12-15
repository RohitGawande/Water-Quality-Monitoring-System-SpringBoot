package com.wqms.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Redirect old public JSP URLs before Tomcat's JSP servlet handles them. */
@Component
public class LegacyJspRedirectFilter extends OncePerRequestFilter {
    private static final Set<String> LEGACY_PAGES = Set.of(
            "/index.jsp", "/user-login.jsp", "/user-register.jsp", "/user-dashboard.jsp",
            "/my-complaints.jsp", "/report-issue.jsp", "/profile.jsp", "/edit-profile.jsp",
            "/admin-login.jsp", "/admin-dashboard.jsp", "/manage-complaints.jsp",
            "/manage-users.jsp", "/complaint-details.jsp");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!LEGACY_PAGES.contains(path)) {
            chain.doFilter(request, response);
            return;
        }
        String canonical = path.equals("/index.jsp") ? "/" : path.substring(0, path.length() - 4);
        String location = request.getContextPath() + canonical;
        if (request.getQueryString() != null) location += "?" + request.getQueryString();
        // 307 retains the HTTP method and form body, including the CSRF token.
        response.setStatus("GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod()) ? 302 : 307);
        response.setHeader("Location", location);
        response.setHeader("Cache-Control", "no-store");
    }
}
