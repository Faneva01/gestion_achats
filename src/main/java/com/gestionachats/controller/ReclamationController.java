package com.gestionachats.controller;

import com.gestionachats.model.Reclamation;
import com.gestionachats.service.ReclamationService;
import com.gestionachats.service.UtilisateurConnecte;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reclamations")
public class ReclamationController {

    private final ReclamationService reclamationService;
    private final UtilisateurConnecte utilisateurConnecte;

    public ReclamationController(ReclamationService reclamationService, UtilisateurConnecte utilisateurConnecte) {
        this.reclamationService = reclamationService;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("reclamations", reclamationService.toutes());
        return "reclamation/liste";
    }

    @GetMapping("/nouvelle/{commandeId}/{ligneId}")
    public String formulaire(@PathVariable Long commandeId, @PathVariable Long ligneId, Model model) {
        model.addAttribute("reclamation", reclamationService.preremplir(commandeId, ligneId));
        model.addAttribute("commandeId", commandeId);
        model.addAttribute("ligneId", ligneId);
        return "reclamation/formulaire";
    }

    @PostMapping("/nouvelle/{commandeId}/{ligneId}")
    public String enregistrer(@PathVariable Long commandeId, @PathVariable Long ligneId,
                              @ModelAttribute Reclamation reclamation, RedirectAttributes redirect) {
        Reclamation enregistree = reclamationService.enregistrer(commandeId, ligneId, reclamation, utilisateurConnecte.get());
        redirect.addFlashAttribute("succes", "Réclamation enregistrée : votre messagerie va s’ouvrir.");
        redirect.addFlashAttribute("ouvrirMail", true);
        return "redirect:/reclamations/" + enregistree.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("reclamation", reclamationService.trouver(id));
        return "reclamation/detail";
    }
}
