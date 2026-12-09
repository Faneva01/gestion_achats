package com.gestionachats.controller;

import com.gestionachats.dto.ProformaForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.CritereComparaison;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Proforma;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.service.ComparaisonService;
import com.gestionachats.service.ConsultationService;
import com.gestionachats.service.DemandeService;
import com.gestionachats.service.ParametreService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/achat/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;
    private final ComparaisonService comparaisonService;
    private final DemandeService demandeService;
    private final ParametreService parametreService;
    private final FournisseurRepository fournisseurRepository;

    public ConsultationController(ConsultationService consultationService, ComparaisonService comparaisonService,
                                  DemandeService demandeService, ParametreService parametreService,
                                  FournisseurRepository fournisseurRepository) {
        this.consultationService = consultationService;
        this.comparaisonService = comparaisonService;
        this.demandeService = demandeService;
        this.parametreService = parametreService;
        this.fournisseurRepository = fournisseurRepository;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("demandes", consultationService.consultationsOuvertes());
        model.addAttribute("minimum", parametreService.nombreMinimumProformas());
        return "achat/consultations";
    }

    @GetMapping("/{id}")
    public String proformas(@PathVariable Long id, Model model) {
        return afficherProformas(id, consultationService.nouveauFormulaire(demandeService.trouver(id)), model);
    }

    @PostMapping("/{id}/proformas")
    public String enregistrerProforma(@PathVariable Long id, @ModelAttribute("form") ProformaForm form,
                                      RedirectAttributes redirect, Model model) {
        Proforma proforma;
        try {
            proforma = consultationService.enregistrer(id, form);
        } catch (RegleMetierException e) {
            // Ressaisie conservée : formulaire réaffiché avec les valeurs saisies
            model.addAttribute("erreur", e.getMessage());
            return afficherProformas(id, form, model);
        }
        redirect.addFlashAttribute("succes", "Pro-forma de " + proforma.getFournisseur().getNom() + " enregistrée.");
        return "redirect:/achat/consultations/" + id;
    }

    private String afficherProformas(Long id, ProformaForm form, Model model) {
        DemandeAchat demande = demandeService.trouver(id);
        model.addAttribute("demande", demande);
        model.addAttribute("proformas", consultationService.proformas(demande));
        model.addAttribute("form", form);
        model.addAttribute("fournisseurs", fournisseurRepository.findByActifTrueOrderByNomAsc());
        model.addAttribute("minimum", parametreService.nombreMinimumProformas());
        return "achat/proformas";
    }

    @PostMapping("/{id}/proformas/{proformaId}/supprimer")
    public String supprimerProforma(@PathVariable Long id, @PathVariable Long proformaId, RedirectAttributes redirect) {
        consultationService.supprimer(proformaId);
        redirect.addFlashAttribute("succes", "Pro-forma supprimée.");
        return "redirect:/achat/consultations/" + id;
    }

    @GetMapping("/{id}/comparaison")
    public String comparaison(@PathVariable Long id,
                              @RequestParam(required = false) List<CritereComparaison> criteres,
                              Model model) {
        DemandeAchat demande = demandeService.trouver(id);
        consultationService.verifierNombreMinimum(demande);
        List<CritereComparaison> criteresChoisis = (criteres == null || criteres.isEmpty())
                ? comparaisonService.criteresParDefaut(demande.isUrgent())
                : criteres.stream().distinct().toList();

        model.addAttribute("demande", demande);
        model.addAttribute("criteresChoisis", criteresChoisis);
        model.addAttribute("tousLesCriteres", CritereComparaison.values());
        model.addAttribute("offres", comparaisonService.classer(consultationService.proformas(demande), criteresChoisis));
        return "achat/comparaison";
    }

    @PostMapping("/{id}/choix")
    public String choisir(@PathVariable Long id, @RequestParam Long proformaId,
                          @RequestParam(required = false) String justification, RedirectAttributes redirect) {
        consultationService.choisirFournisseur(id, proformaId, justification);
        redirect.addFlashAttribute("succes", "Fournisseur choisi : la demande part en approbation.");
        return "redirect:/demandes/" + id;
    }
}
