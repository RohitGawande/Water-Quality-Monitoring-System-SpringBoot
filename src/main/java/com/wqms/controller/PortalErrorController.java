package com.wqms.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/** A real MVC error endpoint, including unmapped URLs and invalid form tokens. */
@Controller
public class PortalErrorController implements ErrorController {
    @RequestMapping("/error")
    public String error(HttpServletRequest request, HttpServletResponse response, Model model) {
        Object attribute = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = attribute instanceof Integer code ? code : 404;
        response.setStatus(status);
        response.setHeader("Cache-Control", "no-store");
        model.addAttribute("errorStatus", status);
        model.addAttribute("errorMessage", switch (status) {
            case 400 -> "The request is incomplete or invalid. Open the form and try again.";
            case 403 -> "The form session has expired or access is denied. Reopen the page and try again.";
            case 404 -> "This page or record could not be found. Use the portal navigation below.";
            case 405 -> "This action must be performed using the appropriate form or link.";
            case 413 -> "The uploaded file is too large. Choose an image under 5 MB.";
            default -> "The request could not be completed. Try again or check the application console.";
        });
        return "error";
    }
}
