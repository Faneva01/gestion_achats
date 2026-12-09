package com.gestionachats.controller;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.FactureService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/commandes")
public class CommandeController {

    private final CommandeService commandeService;
    private final FactureService factureService;

    public CommandeController(CommandeService commandeService, FactureService factureService) {
        this.commandeService = commandeService;
        this.factureService = factureService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("commandes", commandeService.toutes());
        model.addAttribute("demandesACommander", commandeService.demandesACommander());
        return "commande/liste";
    }

    @GetMapping("/nouvelle/{demandeId}")
    public String formulaire(@PathVariable Long demandeId, Model model) {
        model.addAttribute("commande", commandeService.apercu(demandeId));
        model.addAttribute("dateParDefaut", LocalDate.now().plusDays(7));
        return "commande/formulaire";
    }

    @PostMapping("/nouvelle/{demandeId}")
    public String creer(@PathVariable Long demandeId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateLivraisonPrevue,
                        @RequestParam(required = false) String adresseLivraison,
                        @RequestParam(required = false) String conditions,
                        RedirectAttributes redirect, Model model) {
        BonCommande commande;
        try {
            commande = commandeService.creer(demandeId, dateLivraisonPrevue, adresseLivraison, conditions);
        } catch (RegleMetierException e) {
            // Ressaisie conservée : date/adresse/conditions réaffichées telles que saisies
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("commande", commandeService.apercu(demandeId));
            model.addAttribute("dateParDefaut", LocalDate.now().plusDays(7));
            model.addAttribute("dateLivraisonPrevue", dateLivraisonPrevue);
            model.addAttribute("adresseLivraison", adresseLivraison);
            model.addAttribute("conditions", conditions);
            return "commande/formulaire";
        }
        redirect.addFlashAttribute("succes", "Bon de commande " + commande.getNumero() + " créé et budget engagé.");
        return "redirect:/commandes/" + commande.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        BonCommande commande = commandeService.trouver(id);
        model.addAttribute("commande", commande);
        model.addAttribute("factures", factureService.facturesDe(commande));
        model.addAttribute("peutEtreCloturee", factureService.peutEtreCloturee(commande));
        return "commande/detail";
    }

    @PostMapping("/{id}/cloturer")
    public String cloturer(@PathVariable Long id, RedirectAttributes redirect) {
        factureService.cloturer(id);
        redirect.addFlashAttribute("succes", "Commande clôturée : la demande d’achat est terminée.");
        return "redirect:/commandes/" + id;
    }
}
