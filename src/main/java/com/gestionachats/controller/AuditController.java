package com.gestionachats.controller;

import com.gestionachats.service.AuditService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/audit")
    public String journal(@RequestParam(required = false) String document, Model model) {
        model.addAttribute("journal", auditService.rechercher(document));
        model.addAttribute("document", document);
        return "audit/journal";
    }
}
