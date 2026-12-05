package com.gestionachats.controller;

import com.gestionachats.service.UtilisateurConnecte;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    private final UtilisateurConnecte utilisateurConnecte;

    public AccueilController(UtilisateurConnecte utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping({"/", "/espace"})
    public String accueil() {
        return "redirect:" + utilisateurConnecte.get().urlEspace();
    }
}
