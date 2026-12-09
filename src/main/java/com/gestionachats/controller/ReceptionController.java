package com.gestionachats.controller;

import com.gestionachats.dto.ReceptionForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.Reception;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.ReceptionService;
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
@RequestMapping("/receptions")
public class ReceptionController {

    private final ReceptionService receptionService;
    private final CommandeService commandeService;
    private final UtilisateurConnecte utilisateurConnecte;

    public ReceptionController(ReceptionService receptionService, CommandeService commandeService,
                               UtilisateurConnecte utilisateurConnecte) {
        this.receptionService = receptionService;
        this.commandeService = commandeService;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("commandes", commandeService.aReceptionner());
        model.addAttribute("receptions", receptionService.toutes());
        return "reception/liste";
    }

    @GetMapping("/nouvelle/{commandeId}")
    public String formulaire(@PathVariable Long commandeId, Model model) {
        return afficherFormulaire(commandeId, receptionService.nouveauFormulaire(commandeService.trouver(commandeId)), model);
    }

    @PostMapping("/nouvelle/{commandeId}")
    public String receptionner(@PathVariable Long commandeId, @ModelAttribute("form") ReceptionForm form,
                               RedirectAttributes redirect, Model model) {
        Reception reception;
        try {
            reception = receptionService.receptionner(commandeId, form, utilisateurConnecte.get());
        } catch (RegleMetierException e) {
            // Ressaisie conservée : quantités saisies réaffichées dans le formulaire
            model.addAttribute("erreur", e.getMessage());
            return afficherFormulaire(commandeId, form, model);
        }
        redirect.addFlashAttribute("succes", "Réception " + reception.getNumero() + " validée : stock mis à jour.");
        return "redirect:/receptions/" + reception.getId();
    }

    private String afficherFormulaire(Long commandeId, ReceptionForm form, Model model) {
        model.addAttribute("commande", commandeService.trouver(commandeId));
        model.addAttribute("form", form);
        return "reception/formulaire";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("reception", receptionService.trouver(id));
        return "reception/detail";
    }
}
