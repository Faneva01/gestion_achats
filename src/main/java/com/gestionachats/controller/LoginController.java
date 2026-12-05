package com.gestionachats.controller;

import com.gestionachats.repository.UtilisateurRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    private final UtilisateurRepository utilisateurRepository;

    public LoginController(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("comptes", utilisateurRepository.findAllByOrderByNomAsc());
        return "login";
    }
}
