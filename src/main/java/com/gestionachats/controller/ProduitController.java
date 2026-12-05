package com.gestionachats.controller;

import com.gestionachats.model.Produit;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.repository.ProduitRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produits")
public class ProduitController {

    private final ProduitRepository produitRepository;

    public ProduitController(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    @GetMapping
    public String liste(@RequestParam(required = false) Long id, Model model) {
        Produit produit = id == null ? new Produit() : produitRepository.findById(id).orElseThrow();
        model.addAttribute("produits", produitRepository.findAllByOrderByDesignationAsc());
        model.addAttribute("produit", produit);
        model.addAttribute("types", TypeAchat.values());
        return "referentiel/produits";
    }

    @PostMapping
    public String enregistrer(@ModelAttribute Produit produit, RedirectAttributes redirect) {
        produitRepository.save(produit);
        redirect.addFlashAttribute("succes", "Produit « " + produit.getDesignation() + " » enregistré.");
        return "redirect:/produits";
    }
}
