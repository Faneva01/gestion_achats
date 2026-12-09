package com.gestionachats.controller;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Direction;
import com.gestionachats.model.Role;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.service.UtilisateurService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UtilisateurService utilisateurService;
    private final DirectionRepository directionRepository;

    public AdminController(UtilisateurService utilisateurService, DirectionRepository directionRepository) {
        this.utilisateurService = utilisateurService;
        this.directionRepository = directionRepository;
    }

    @GetMapping("/utilisateurs")
    public String utilisateurs(@RequestParam(required = false) Long id, Model model) {
        return afficherUtilisateurs(id == null ? null : utilisateurService.trouver(id), model);
    }

    @PostMapping("/utilisateurs")
    public String enregistrerUtilisateur(@RequestParam(required = false) Long id,
                                         @RequestParam String nom,
                                         @RequestParam String email,
                                         @RequestParam(required = false) String motDePasse,
                                         @RequestParam Long directionId,
                                         @RequestParam(required = false) List<Role> roles,
                                         @RequestParam(defaultValue = "false") boolean actif,
                                         RedirectAttributes redirect, Model model) {
        try {
            utilisateurService.enregistrer(id, nom, email, motDePasse, directionId, roles, actif);
        } catch (RegleMetierException e) {
            // Ressaisie conservée (mot de passe jamais réaffiché) : sélection reconstituée depuis la saisie
            model.addAttribute("erreur", e.getMessage());
            Utilisateur saisie = new Utilisateur(nom, email, "", directionRepository.findById(directionId).orElse(null),
                    roles == null ? new Role[0] : roles.toArray(new Role[0]));
            saisie.setId(id);
            saisie.setActif(actif);
            return afficherUtilisateurs(saisie, model);
        }
        redirect.addFlashAttribute("succes", "Utilisateur « " + nom + " » enregistré.");
        return "redirect:/admin/utilisateurs";
    }

    private String afficherUtilisateurs(Utilisateur selection, Model model) {
        model.addAttribute("utilisateurs", utilisateurService.tous());
        model.addAttribute("selection", selection);
        model.addAttribute("directions", directionRepository.findAllByOrderByNomAsc());
        model.addAttribute("roles", Role.values());
        return "admin/utilisateurs";
    }

    @GetMapping("/directions")
    public String directions(@RequestParam(required = false) Long id, Model model) {
        return afficherDirections(id == null ? null : directionRepository.findById(id).orElseThrow(), model);
    }

    @PostMapping("/directions")
    public String enregistrerDirection(@RequestParam(required = false) Long id, @RequestParam String code,
                                       @RequestParam String nom, RedirectAttributes redirect, Model model) {
        try {
            Direction direction = id == null ? new Direction(code, nom) : directionRepository.findById(id).orElseThrow();
            direction.setCode(code);
            direction.setNom(nom);
            directionRepository.save(direction);
        } catch (RuntimeException e) {
            // Ressaisie conservée (ex. code déjà utilisé) : formulaire réaffiché avec la saisie
            model.addAttribute("erreur", e.getMessage());
            Direction saisie = new Direction(code, nom);
            saisie.setId(id);
            return afficherDirections(saisie, model);
        }
        redirect.addFlashAttribute("succes", "Direction « " + nom + " » enregistrée.");
        return "redirect:/admin/directions";
    }

    private String afficherDirections(Direction selection, Model model) {
        model.addAttribute("directions", directionRepository.findAllByOrderByNomAsc());
        model.addAttribute("selection", selection);
        return "admin/directions";
    }
}
