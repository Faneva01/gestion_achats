package com.gestionachats.controller;

import com.gestionachats.dto.FactureForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.DecisionFacture;
import com.gestionachats.model.Facture;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.FactureService;
import com.gestionachats.service.ParametreService;
import com.gestionachats.service.UtilisateurConnecte;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/factures")
public class FactureController {

    private final FactureService factureService;
    private final CommandeService commandeService;
    private final ParametreService parametreService;
    private final UtilisateurConnecte utilisateurConnecte;

    public FactureController(FactureService factureService, CommandeService commandeService,
                             ParametreService parametreService, UtilisateurConnecte utilisateurConnecte) {
        this.factureService = factureService;
        this.commandeService = commandeService;
        this.parametreService = parametreService;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("factures", factureService.toutes());
        model.addAttribute("commandesAFacturer", factureService.commandesAFacturer());
        return "facture/liste";
    }

    @GetMapping("/nouvelle/{commandeId}")
    public String formulaire(@PathVariable Long commandeId, Model model) {
        return afficherFormulaire(commandeId, factureService.nouveauFormulaire(commandeService.trouver(commandeId)), model);
    }

    @PostMapping("/nouvelle/{commandeId}")
    public String enregistrer(@PathVariable Long commandeId, @ModelAttribute("form") FactureForm form,
                              RedirectAttributes redirect, Model model) {
        Facture facture;
        try {
            facture = factureService.enregistrer(commandeId, form);
        } catch (RegleMetierException e) {
            // Ressaisie conservée : lignes facturées saisies réaffichées
            model.addAttribute("erreur", e.getMessage());
            return afficherFormulaire(commandeId, form, model);
        }
        redirect.addFlashAttribute(facture.estConforme() ? "succes" : "erreur",
                "Facture " + facture.getNumero() + " : " + facture.getStatut().getLibelle() + ".");
        return "redirect:/factures/" + facture.getId();
    }

    private String afficherFormulaire(Long commandeId, FactureForm form, Model model) {
        model.addAttribute("commande", commandeService.trouver(commandeId));
        model.addAttribute("form", form);
        return "facture/saisie";
    }

    @GetMapping("/{id}")
    public String rapprochement(@PathVariable Long id, Model model) {
        model.addAttribute("facture", factureService.trouver(id));
        model.addAttribute("tolerance", parametreService.tolerancePrixPourcent());
        model.addAttribute("decisions", DecisionFacture.values());
        return "facture/rapprochement";
    }

    @PostMapping("/{id}/paiement")
    public String payer(@PathVariable Long id, @RequestParam BigDecimal montant,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        @RequestParam(required = false) String mode, @RequestParam(required = false) String reference,
                        RedirectAttributes redirect) {
        factureService.payer(id, montant, date, mode, reference, utilisateurConnecte.get());
        redirect.addFlashAttribute("succes", "Paiement enregistré.");
        return "redirect:/factures/" + id;
    }

    @PostMapping("/{id}/decision")
    public String decider(@PathVariable Long id, @RequestParam DecisionFacture decision,
                          @RequestParam(required = false) String motif, RedirectAttributes redirect) {
        factureService.decider(id, decision, motif, utilisateurConnecte.get());
        redirect.addFlashAttribute("succes", "Décision enregistrée : " + decision.getLibelle() + ".");
        return "redirect:/factures/" + id;
    }
}
