package com.gestionachats.controller;

import com.gestionachats.service.TraitementDemandeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/achat/demandes")
public class TraitementDemandeController {

    private final TraitementDemandeService traitementService;

    public TraitementDemandeController(TraitementDemandeService traitementService) {
        this.traitementService = traitementService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("demandes", traitementService.demandesATraiter());
        return "achat/verification-stock";
    }

    @PostMapping("/{id}/dispatcher")
    public String dispatcher(@PathVariable Long id, RedirectAttributes redirect) {
        traitementService.dispatcherDepuisLeStock(id);
        redirect.addFlashAttribute("succes", "Produits disponibles dispatchés depuis le stock.");
        return "redirect:/achat/demandes";
    }

    @PostMapping("/{id}/lancer-achat")
    public String lancerAchat(@PathVariable Long id, RedirectAttributes redirect) {
        traitementService.lancerAchat(id);
        redirect.addFlashAttribute("succes", "Processus d'achat lancé : saisissez les pro-formas.");
        return "redirect:/achat/demandes";
    }
}
