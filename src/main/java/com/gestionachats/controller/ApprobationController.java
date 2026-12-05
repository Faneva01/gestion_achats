package com.gestionachats.controller;

import com.gestionachats.model.Decision;
import com.gestionachats.model.TypeSeuil;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.service.ApprobationService;
import com.gestionachats.service.SeuilService;
import com.gestionachats.service.UtilisateurConnecte;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/approbations")
public class ApprobationController {

    private final ApprobationService approbationService;
    private final SeuilService seuilService;
    private final UtilisateurConnecte utilisateurConnecte;

    public ApprobationController(ApprobationService approbationService, SeuilService seuilService,
                                 UtilisateurConnecte utilisateurConnecte) {
        this.approbationService = approbationService;
        this.seuilService = seuilService;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public String liste(Model model) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        model.addAttribute("demandes", approbationService.demandesVisibles(utilisateur));
        model.addAttribute("seuils", seuilService.seuils(TypeSeuil.APPROBATION));
        model.addAttribute("estDG", utilisateur.aUnDesRoles("DIRECTION_GENERALE"));
        return "approbation/liste";
    }

    @PostMapping("/{id}")
    public String decider(@PathVariable Long id, @RequestParam Decision decision,
                          @RequestParam(required = false) String motif,
                          @RequestParam(defaultValue = "false") boolean directDG,
                          RedirectAttributes redirect) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        if (directDG) {
            approbationService.deciderDirectementDG(id, decision, motif, utilisateur);
        } else {
            approbationService.decider(id, decision, motif, utilisateur);
        }
        redirect.addFlashAttribute("succes", "Décision enregistrée : " + decision.getLibelle() + ".");
        return "redirect:/approbations";
    }
}
