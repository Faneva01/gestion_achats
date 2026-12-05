package com.gestionachats.controller;

import com.gestionachats.model.Direction;
import com.gestionachats.model.Role;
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
        model.addAttribute("utilisateurs", utilisateurService.tous());
        model.addAttribute("selection", id == null ? null : utilisateurService.trouver(id));
        model.addAttribute("directions", directionRepository.findAllByOrderByNomAsc());
        model.addAttribute("roles", Role.values());
        return "admin/utilisateurs";
    }

    @PostMapping("/utilisateurs")
    public String enregistrerUtilisateur(@RequestParam(required = false) Long id,
                                         @RequestParam String nom,
                                         @RequestParam String email,
                                         @RequestParam(required = false) String motDePasse,
                                         @RequestParam Long directionId,
                                         @RequestParam(required = false) List<Role> roles,
                                         @RequestParam(defaultValue = "false") boolean actif,
                                         RedirectAttributes redirect) {
        utilisateurService.enregistrer(id, nom, email, motDePasse, directionId, roles, actif);
        redirect.addFlashAttribute("succes", "Utilisateur « " + nom + " » enregistré.");
        return "redirect:/admin/utilisateurs";
    }

    @GetMapping("/directions")
    public String directions(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("directions", directionRepository.findAllByOrderByNomAsc());
        model.addAttribute("selection", id == null ? null : directionRepository.findById(id).orElseThrow());
        return "admin/directions";
    }

    @PostMapping("/directions")
    public String enregistrerDirection(@RequestParam(required = false) Long id, @RequestParam String code,
                                       @RequestParam String nom, RedirectAttributes redirect) {
        Direction direction = id == null ? new Direction(code, nom) : directionRepository.findById(id).orElseThrow();
        direction.setCode(code);
        direction.setNom(nom);
        directionRepository.save(direction);
        redirect.addFlashAttribute("succes", "Direction « " + nom + " » enregistrée.");
        return "redirect:/admin/directions";
    }
}
