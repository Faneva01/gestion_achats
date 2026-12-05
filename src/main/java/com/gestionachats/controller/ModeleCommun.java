package com.gestionachats.controller;

import com.gestionachats.model.Utilisateur;
import com.gestionachats.service.MenuService;
import com.gestionachats.service.MenuService.MenuSection;
import com.gestionachats.service.UtilisateurConnecte;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "com.gestionachats.controller")
public class ModeleCommun {

    private final UtilisateurConnecte utilisateurConnecte;
    private final MenuService menuService;

    public ModeleCommun(UtilisateurConnecte utilisateurConnecte, MenuService menuService) {
        this.utilisateurConnecte = utilisateurConnecte;
        this.menuService = menuService;
    }

    @ModelAttribute
    public void ajouterInfosCommunes(Model model, HttpServletRequest request) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        if (utilisateur == null) {
            return;
        }
        List<MenuSection> menu = menuService.construireMenu(utilisateur);
        model.addAttribute("utilisateur", utilisateur);
        model.addAttribute("menu", menu);
        model.addAttribute("menuActif", menuService.itemActif(menu, request.getRequestURI()));
        model.addAttribute("espaceLibelle", utilisateur.libelleEspace());
        model.addAttribute("roleCouleur", utilisateur.couleurEspace());
    }
}
