package com.gestionachats.controller;

import com.gestionachats.model.BonCommande;
import com.gestionachats.service.CommandeService;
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

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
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
                        RedirectAttributes redirect) {
        BonCommande commande = commandeService.creer(demandeId, dateLivraisonPrevue, adresseLivraison, conditions);
        redirect.addFlashAttribute("succes", "Bon de commande " + commande.getNumero() + " créé et budget engagé.");
        return "redirect:/commandes/" + commande.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("commande", commandeService.trouver(id));
        return "commande/detail";
    }
}
