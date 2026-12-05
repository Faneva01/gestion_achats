package com.gestionachats.controller;

import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.service.BudgetService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetService budgetService;
    private final DirectionRepository directionRepository;

    public BudgetController(BudgetService budgetService, DirectionRepository directionRepository) {
        this.budgetService = budgetService;
        this.directionRepository = directionRepository;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("budgets", budgetService.tous());
        model.addAttribute("directions", directionRepository.findAllByOrderByNomAsc());
        model.addAttribute("anneeCourante", LocalDate.now().getYear());
        return "referentiel/budgets";
    }

    @PostMapping
    public String enregistrer(@RequestParam Long directionId, @RequestParam int annee,
                              @RequestParam BigDecimal montantAlloue, RedirectAttributes redirect) {
        budgetService.enregistrer(directionId, annee, montantAlloue);
        redirect.addFlashAttribute("succes", "Budget enregistré.");
        return "redirect:/budgets";
    }
}
