package com.gestionachats.controller;

import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Facture;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.StatutFacture;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.service.ApprobationService;
import com.gestionachats.service.AuditService;
import com.gestionachats.service.BudgetService;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.ConsultationService;
import com.gestionachats.service.DemandeService;
import com.gestionachats.service.FactureService;
import com.gestionachats.service.ReceptionService;
import com.gestionachats.service.StockService;
import com.gestionachats.service.TraitementDemandeService;
import com.gestionachats.service.UtilisateurConnecte;
import com.gestionachats.service.UtilisateurService;
import com.gestionachats.service.ValidationBudgetService;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/espace")
public class EspaceController {

    private final UtilisateurConnecte utilisateurConnecte;
    private final DemandeService demandeService;
    private final ApprobationService approbationService;
    private final BudgetService budgetService;
    private final ValidationBudgetService validationBudgetService;
    private final TraitementDemandeService traitementService;
    private final ConsultationService consultationService;
    private final CommandeService commandeService;
    private final ReceptionService receptionService;
    private final FactureService factureService;
    private final StockService stockService;
    private final UtilisateurService utilisateurService;
    private final AuditService auditService;
    private final DirectionRepository directionRepository;
    private final FournisseurRepository fournisseurRepository;

    public EspaceController(UtilisateurConnecte utilisateurConnecte, DemandeService demandeService,
                            ApprobationService approbationService, BudgetService budgetService,
                            ValidationBudgetService validationBudgetService, TraitementDemandeService traitementService,
                            ConsultationService consultationService, CommandeService commandeService,
                            ReceptionService receptionService, FactureService factureService,
                            StockService stockService, UtilisateurService utilisateurService,
                            AuditService auditService, DirectionRepository directionRepository,
                            FournisseurRepository fournisseurRepository) {
        this.utilisateurConnecte = utilisateurConnecte;
        this.demandeService = demandeService;
        this.approbationService = approbationService;
        this.budgetService = budgetService;
        this.validationBudgetService = validationBudgetService;
        this.traitementService = traitementService;
        this.consultationService = consultationService;
        this.commandeService = commandeService;
        this.receptionService = receptionService;
        this.factureService = factureService;
        this.stockService = stockService;
        this.utilisateurService = utilisateurService;
        this.auditService = auditService;
        this.directionRepository = directionRepository;
        this.fournisseurRepository = fournisseurRepository;
    }

    @GetMapping("/utilisateur")
    public String utilisateur(Model model) {
        ajouterMesDemandes(model);
        return "espace/utilisateur";
    }

    @GetMapping("/direction")
    public String direction(Model model) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        ajouterMesDemandes(model);
        model.addAttribute("aApprouver", approbationService.aApprouverPar(utilisateur));
        model.addAttribute("demandesDirection", demandeService.enCours(demandeService.lister("direction", utilisateur)));
        model.addAttribute("budget", budgetService.budgetDe(utilisateur.getDirection()).orElse(null));
        return "espace/direction";
    }

    @GetMapping("/finance")
    public String finance(Model model) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        List<Facture> aPayer = factureService.toutes().stream().filter(Facture::estPayable).toList();
        model.addAttribute("validations", validationBudgetService.demandesAValider(utilisateur));
        model.addAttribute("facturesBloquees", factureService.parStatut(StatutFacture.BLOQUEE));
        model.addAttribute("facturesAPayer", aPayer);
        model.addAttribute("montantAPayer", aPayer.stream().map(Facture::resteAPayer).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("aApprouver", approbationService.aApprouverPar(utilisateur));
        model.addAttribute("budgets", budgetService.budgetsActuels());
        return "espace/finance";
    }

    @GetMapping("/achat")
    public String achat(Model model) {
        model.addAttribute("aTraiter", traitementService.demandesATraiter());
        model.addAttribute("consultations", consultationService.consultationsOuvertes());
        model.addAttribute("aCommander", commandeService.demandesACommander());
        model.addAttribute("aReceptionner", commandeService.aReceptionner());
        model.addAttribute("aFacturer", factureService.commandesAFacturer());
        return "espace/achat";
    }

    @GetMapping("/magasin")
    public String magasin(Model model) {
        model.addAttribute("aReceptionner", commandeService.aReceptionner());
        model.addAttribute("quarantaines", receptionService.quarantainesEnCours());
        model.addAttribute("sousLeSeuil", stockService.sousLeSeuil());
        return "espace/magasin";
    }

    @GetMapping("/direction-generale")
    public String directionGenerale(Model model) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        model.addAttribute("enApprobation", approbationService.demandesVisibles(utilisateur));
        model.addAttribute("totalEngage", budgetService.totalEngage());
        model.addAttribute("commandesEnCours", commandeService.aReceptionner().size());
        model.addAttribute("facturesBloquees", factureService.parStatut(StatutFacture.BLOQUEE).size());
        model.addAttribute("budgets", budgetService.budgetsActuels());
        return "espace/direction-generale";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("nbUtilisateurs", utilisateurService.tous().size());
        model.addAttribute("nbDirections", directionRepository.count());
        model.addAttribute("nbFournisseurs", fournisseurRepository.count());
        model.addAttribute("journal", auditService.rechercher(null).stream().limit(8).toList());
        return "espace/admin";
    }

    private void ajouterMesDemandes(Model model) {
        List<DemandeAchat> mesDemandes = demandeService.lister("mes", utilisateurConnecte.get());
        model.addAttribute("mesDemandes", mesDemandes.stream().limit(6).toList());
        model.addAttribute("nbDemandes", mesDemandes.size());
        model.addAttribute("nbEnCours", demandeService.enCours(mesDemandes).size());
        model.addAttribute("nbBrouillons", mesDemandes.stream().filter(d -> d.getStatut() == StatutDemande.BROUILLON).count());
    }
}
