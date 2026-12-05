package com.gestionachats.controller;

import com.gestionachats.model.Role;
import com.gestionachats.model.TypeSeuil;
import com.gestionachats.service.ParametreService;
import com.gestionachats.service.SeuilService;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parametres")
public class ParametreController {

    private final SeuilService seuilService;
    private final ParametreService parametreService;

    public ParametreController(SeuilService seuilService, ParametreService parametreService) {
        this.seuilService = seuilService;
        this.parametreService = parametreService;
    }

    @GetMapping
    public String afficher(Model model) {
        model.addAttribute("seuilsBudget", seuilService.seuils(TypeSeuil.BUDGET));
        model.addAttribute("seuilsApprobation", seuilService.seuils(TypeSeuil.APPROBATION));
        model.addAttribute("parametres", parametreService.tous());
        model.addAttribute("roles", Role.values());
        return "referentiel/parametres";
    }

    @PostMapping("/seuils/{id}")
    public String modifierSeuil(@PathVariable Long id, @RequestParam(required = false) BigDecimal montantMax,
                                @RequestParam Role role, RedirectAttributes redirect) {
        seuilService.modifier(id, montantMax, role);
        redirect.addFlashAttribute("succes", "Seuil modifié.");
        return "redirect:/parametres";
    }

    @PostMapping
    public String modifierParametres(@RequestParam Map<String, String> valeurs, RedirectAttributes redirect) {
        parametreService.modifier(valeurs);
        redirect.addFlashAttribute("succes", "Paramètres enregistrés.");
        return "redirect:/parametres";
    }
}
