package com.wqms.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.method.HandlerMethod;
import com.wqms.controller.PortalController;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final SecureRandom random = new SecureRandom();
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sessionCsrfInterceptor());
    }

    public HandlerInterceptor sessionCsrfInterceptor() {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                if (!(handler instanceof HandlerMethod method) || !PortalController.class.isAssignableFrom(method.getBeanType())) return true;
                response.setHeader("Cache-Control", "no-store");
                response.setHeader("X-Content-Type-Options", "nosniff");
                response.setHeader("X-Frame-Options", "DENY");
                HttpSession session = request.getSession();
                String token = (String) session.getAttribute("csrfToken");
                if ("POST".equals(request.getMethod())) {
                    String submitted = request.getParameter("_csrf");
                    if (token == null || submitted == null || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), submitted.getBytes(StandardCharsets.UTF_8))) {
                        response.sendError(403, "Invalid form token. Reload the page and try again.");
                        return false;
                    }
                }
                if (token == null) {
                    byte[] bytes = new byte[32];
                    random.nextBytes(bytes);
                    session.setAttribute("csrfToken", Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
                }
                return true;
            }
        };
    }
}
