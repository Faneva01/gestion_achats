package com.gestionachats.controller;

import com.gestionachats.model.Decision;
import com.gestionachats.model.TypeSeuil;
import com.gestionachats.service.SeuilService;
import com.gestionachats.service.UtilisateurConnecte;
import com.gestionachats.service.ValidationBudgetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finance/validations")
public class FinanceController {

    private final ValidationBudgetService validationBudgetService;
    private final SeuilService seuilService;
    private final UtilisateurConnecte utilisateurConnecte;

    public FinanceController(ValidationBudgetService validationBudgetService, SeuilService seuilService,
                             UtilisateurConnecte utilisateurConnecte) {
        this.validationBudgetService = validationBudgetService;
        this.seuilService = seuilService;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("lignes", validationBudgetService.demandesAValider(utilisateurConnecte.get()));
        model.addAttribute("seuils", seuilService.seuils(TypeSeuil.BUDGET));
        return "finance/validations";
    }

    @PostMapping("/{id}")
    public String decider(@PathVariable Long id, @RequestParam Decision decision,
                          @RequestParam(required = false) String motif, RedirectAttributes redirect) {
        validationBudgetService.decider(id, decision, motif, utilisateurConnecte.get());
        redirect.addFlashAttribute("succes", "Décision enregistrée : " + decision.getLibelle() + ".");
        return "redirect:/finance/validations";
    }
}
