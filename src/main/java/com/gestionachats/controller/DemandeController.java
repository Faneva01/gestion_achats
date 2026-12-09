package com.gestionachats.controller;

import com.gestionachats.dto.DemandeForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.service.AuditService;
import com.gestionachats.service.ConsultationService;
import com.gestionachats.service.DemandeService;
import com.gestionachats.service.UtilisateurConnecte;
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
@RequestMapping("/demandes")
public class DemandeController {

    private final DemandeService demandeService;
    private final ProduitRepository produitRepository;
    private final DirectionRepository directionRepository;
    private final AuditService auditService;
    private final ConsultationService consultationService;
    private final UtilisateurConnecte utilisateurConnecte;

    public DemandeController(DemandeService demandeService, ProduitRepository produitRepository,
                             DirectionRepository directionRepository,
                             AuditService auditService, ConsultationService consultationService,
                             UtilisateurConnecte utilisateurConnecte) {
        this.demandeService = demandeService;
        this.produitRepository = produitRepository;
        this.directionRepository = directionRepository;
        this.auditService = auditService;
        this.consultationService = consultationService;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "mes") String vue, Model model) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        model.addAttribute("demandes", demandeService.lister(vue, utilisateur));
        model.addAttribute("vue", vue);
        model.addAttribute("peutVoirToutes", demandeService.peutVoirToutes(utilisateur));
        return "demande/liste";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        DemandeForm form = demandeService.formulaire(null);
        form.setDirectionId(utilisateurConnecte.get().getDirection().getId());
        return afficherFormulaire(form, model);
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        return afficherFormulaire(demandeService.formulaire(demandeService.trouver(id)), model);
    }

    @PostMapping
    public String enregistrer(@ModelAttribute("form") DemandeForm form,
                              @RequestParam(defaultValue = "false") boolean soumettre,
                              RedirectAttributes redirect, Model model) {
        DemandeAchat demande;
        try {
            demande = demandeService.enregistrer(form, soumettre, utilisateurConnecte.get());
        } catch (RegleMetierException e) {
            // Ressaisie conservée : on réaffiche le formulaire rempli plutôt que de perdre la saisie
            form.completerAuMoinsUneLigne();
            model.addAttribute("erreur", e.getMessage());
            return afficherFormulaire(form, model);
        }
        redirect.addFlashAttribute("succes", "Demande " + demande.getReference()
                + (soumettre ? " soumise à la validation budgétaire." : " enregistrée en brouillon."));
        return "redirect:/demandes/" + demande.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        DemandeAchat demande = demandeService.trouver(id);
        demandeService.verifierAcces(demande, utilisateurConnecte.get());
        model.addAttribute("demande", demande);
        model.addAttribute("etapes", StatutDemande.etapesDuFlux());
        model.addAttribute("historique", auditService.historique(demande.getReference()));
        model.addAttribute("proformas", consultationService.proformas(demande));
        return "demande/detail";
    }

    @PostMapping("/{id}/soumettre")
    public String soumettre(@PathVariable Long id, RedirectAttributes redirect) {
        demandeService.soumettre(id, utilisateurConnecte.get());
        redirect.addFlashAttribute("succes", "Demande soumise à la validation budgétaire.");
        return "redirect:/demandes/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirect) {
        demandeService.supprimer(id, utilisateurConnecte.get());
        redirect.addFlashAttribute("succes", "Brouillon supprimé.");
        return "redirect:/demandes";
    }

    private String afficherFormulaire(DemandeForm form, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("produits", produitRepository.findAllByOrderByDesignationAsc());
        model.addAttribute("directions", directionRepository.findAllByOrderByNomAsc());
        model.addAttribute("types", TypeAchat.values());
        return "demande/formulaire";
    }
}
