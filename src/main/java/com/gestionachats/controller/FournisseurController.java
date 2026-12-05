package com.gestionachats.controller;

import com.gestionachats.model.Fournisseur;
import com.gestionachats.repository.FournisseurRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {

    private final FournisseurRepository fournisseurRepository;

    public FournisseurController(FournisseurRepository fournisseurRepository) {
        this.fournisseurRepository = fournisseurRepository;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) Long id, Model model) {
        Fournisseur fournisseur = id == null ? new Fournisseur() : fournisseurRepository.findById(id).orElseThrow();
        model.addAttribute("fournisseurs", fournisseurRepository.findAllByOrderByNomAsc());
        model.addAttribute("fournisseur", fournisseur);
        return "referentiel/fournisseurs";
    }

    @PostMapping
    public String enregistrer(@ModelAttribute Fournisseur fournisseur, RedirectAttributes redirect) {
        fournisseurRepository.save(fournisseur);
        redirect.addFlashAttribute("succes", "Fournisseur « " + fournisseur.getNom() + " » enregistré.");
        return "redirect:/fournisseurs";
    }
}
