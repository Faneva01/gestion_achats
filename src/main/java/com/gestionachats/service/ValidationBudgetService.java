package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Approbation;
import com.gestionachats.model.Budget;
import com.gestionachats.model.Decision;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Role;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.Utilisateur;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValidationBudgetService {

    public record DemandeAValider(DemandeAchat demande, Role roleRequis, BigDecimal budgetDisponible,
                                  boolean depasseBudget, boolean peutDecider, String raisonBlocage) {
    }

    private final DemandeService demandeService;
    private final SeuilService seuilService;
    private final BudgetService budgetService;

    public ValidationBudgetService(DemandeService demandeService, SeuilService seuilService,
                                   BudgetService budgetService) {
        this.demandeService = demandeService;
        this.seuilService = seuilService;
        this.budgetService = budgetService;
    }

    public List<DemandeAValider> demandesAValider(Utilisateur utilisateur) {
        return demandeService.parStatut(StatutDemande.SOUMISE).stream()
                .map(demande -> analyser(demande, utilisateur))
                .toList();
    }

    @Transactional
    public void decider(Long demandeId, Decision decision, String motif, Utilisateur utilisateur) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.SOUMISE);

        DemandeAValider analyse = analyser(demande, utilisateur);
        if (!analyse.peutDecider()) {
            throw new RegleMetierException(analyse.raisonBlocage());
        }
        if (decision == Decision.APPROUVEE && analyse.depasseBudget()) {
            throw new RegleMetierException("Budget insuffisant pour la " + demande.getDirection().getNom());
        }
        if (decision == Decision.REJETEE && (motif == null || motif.isBlank())) {
            throw new RegleMetierException("Le motif est obligatoire pour un rejet");
        }

        demande.ajouterApprobation(new Approbation(demande, "Budget", utilisateur, decision, motif));
        StatutDemande nouveauStatut = decision == Decision.APPROUVEE ? StatutDemande.VALIDEE_FINANCE : StatutDemande.REJETEE;
        demandeService.changerStatut(demande, nouveauStatut, "VALIDATION_BUDGET", motif);
    }

    private DemandeAValider analyser(DemandeAchat demande, Utilisateur utilisateur) {
        BigDecimal montant = demande.montantEstime();
        Role roleRequis = seuilService.roleValidationBudget(montant);
        Budget budget = budgetService.budgetActuel(demande.getDirection());
        boolean depasseBudget = montant.compareTo(budget.disponible()) > 0;

        String raisonBlocage = null;
        if (!utilisateur.aLeRole(roleRequis)) {
            raisonBlocage = "Réservé au rôle " + roleRequis.getLibelle();
        } else if (demande.getDemandeur().getId().equals(utilisateur.getId())) {
            raisonBlocage = "Vous ne pouvez pas valider votre propre demande";
        }
        return new DemandeAValider(demande, roleRequis, budget.disponible(), depasseBudget,
                raisonBlocage == null, raisonBlocage);
    }
}
