package com.victorclossduarte.startupRush.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Thymeleaf 3.1 no longer exposes #httpServletRequest to templates,
 * so the current path is added to every model for the sidebar highlight.
 */
@ControllerAdvice
public class CurrentUriAdvice {

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
