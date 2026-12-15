package com.wqms.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(Model model) {
        model.addAttribute("errorStatus", 409);
        model.addAttribute("errorMessage", "The record conflicts with existing data. Check that the email is unique.");
        return "error";
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public String uploadTooLarge(Model model) {
        model.addAttribute("errorStatus", 413);
        model.addAttribute("errorMessage", "Images must be 5 MB or smaller.");
        return "error";
    }
    @ExceptionHandler(ResponseStatusException.class)
    public String status(ResponseStatusException ex, HttpServletResponse response, Model model) {
        response.setStatus(ex.getStatusCode().value());
        model.addAttribute("errorStatus", ex.getStatusCode().value());
        model.addAttribute("errorMessage", "The requested record is unavailable or you do not have access.");
        return "error";
    }
}
