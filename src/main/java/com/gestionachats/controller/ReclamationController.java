package com.gestionachats.controller;

import com.gestionachats.exception.RegleMetierException;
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
                              @ModelAttribute Reclamation reclamation, RedirectAttributes redirect, Model model) {
        Reclamation enregistree;
        try {
            enregistree = reclamationService.enregistrer(commandeId, ligneId, reclamation, utilisateurConnecte.get());
        } catch (RegleMetierException e) {
            // Ressaisie conservée : réclamation réaffichée avec les valeurs saisies
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("reclamation", reclamation);
            model.addAttribute("commandeId", commandeId);
            model.addAttribute("ligneId", ligneId);
            return "reclamation/formulaire";
        }
        if (enregistree.isEnvoyee()) {
            redirect.addFlashAttribute("succes", "Réclamation enregistrée et envoyée par mail à " + enregistree.getDestinataire() + ".");
        } else {
            redirect.addFlashAttribute("erreur", "Réclamation enregistrée mais le mail n’a pas pu être envoyé : "
                    + "utilisez le bouton « Ouvrir dans la messagerie ».");
        }
        return "redirect:/reclamations/" + enregistree.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("reclamation", reclamationService.trouver(id));
        return "reclamation/detail";
    }
}
