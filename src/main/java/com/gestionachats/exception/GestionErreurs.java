package com.gestionachats.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.support.RequestContextUtils;

@ControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(RegleMetierException.class)
    public String regleMetier(RegleMetierException e, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("erreur", e.getMessage());
        String pagePrecedente = request.getHeader("Referer");
        return "redirect:" + (pagePrecedente != null ? pagePrecedente : "/");
    }
}
