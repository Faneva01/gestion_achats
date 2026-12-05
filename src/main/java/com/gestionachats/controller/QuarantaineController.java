package com.gestionachats.controller;

import com.gestionachats.service.ReceptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/stock/quarantaine")
public class QuarantaineController {

    private final ReceptionService receptionService;

    public QuarantaineController(ReceptionService receptionService) {
        this.receptionService = receptionService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("quarantaines", receptionService.quarantaines());
        return "stock/quarantaine";
    }

    @PostMapping("/{id}/liberer")
    public String liberer(@PathVariable Long id, RedirectAttributes redirect) {
        receptionService.libererQuarantaine(id);
        redirect.addFlashAttribute("succes", "Lot libéré vers le stock disponible.");
        return "redirect:/stock/quarantaine";
    }

    @PostMapping("/{id}/retourner")
    public String retourner(@PathVariable Long id, RedirectAttributes redirect) {
        receptionService.retournerQuarantaine(id);
        redirect.addFlashAttribute("succes", "Lot retourné au fournisseur : un bon de retour a été généré.");
        return "redirect:/stock/quarantaine";
    }
}
