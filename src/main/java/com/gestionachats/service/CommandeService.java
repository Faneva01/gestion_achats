package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.Budget;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.StatutCommande;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.repository.BonCommandeRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommandeService {

    private final BonCommandeRepository commandeRepository;
    private final DemandeService demandeService;
    private final BudgetService budgetService;
    private final AuditService auditService;

    public CommandeService(BonCommandeRepository commandeRepository, DemandeService demandeService,
                           BudgetService budgetService, AuditService auditService) {
        this.commandeRepository = commandeRepository;
        this.demandeService = demandeService;
        this.budgetService = budgetService;
        this.auditService = auditService;
    }

    public List<BonCommande> toutes() {
        return commandeRepository.findAllByOrderByIdDesc();
    }

    public List<BonCommande> aReceptionner() {
        return commandeRepository.findByStatutInOrderByIdAsc(
                List.of(StatutCommande.ENVOYE, StatutCommande.RECEPTION_PARTIELLE));
    }

    public List<DemandeAchat> demandesACommander() {
        return demandeService.parStatut(StatutDemande.APPROUVEE);
    }

    public BonCommande trouver(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Bon de commande introuvable"));
    }

    public Optional<BonCommande> commandeDe(DemandeAchat demande) {
        return commandeRepository.findByDemande(demande);
    }

    public BonCommande apercu(Long demandeId) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.APPROUVEE);
        return new BonCommande("(nouveau)", demande);
    }

    @Transactional
    public BonCommande creer(Long demandeId, LocalDate dateLivraison, String adresse, String conditions) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.APPROUVEE);
        if (dateLivraison == null || dateLivraison.isBefore(LocalDate.now())) {
            throw new RegleMetierException("La date de livraison prévue doit être aujourd'hui ou plus tard");
        }

        String numero = Numerotation.reference("BC", commandeRepository.count() + 1);
        BonCommande commande = new BonCommande(numero, demande);
        commande.setDateLivraisonPrevue(dateLivraison);
        commande.setAdresseLivraison(adresse);
        commande.setConditions(conditions);

        Budget budget = budgetService.budgetActuel(demande.getDirection());
        if (budget.disponible().compareTo(commande.totalTTC()) < 0) {
            throw new RegleMetierException("Budget insuffisant pour la " + demande.getDirection().getNom());
        }
        budget.engager(commande.totalTTC());

        commandeRepository.save(commande);
        auditService.enregistrer("CREATION_BC", numero, null, StatutCommande.ENVOYE, null);
        demandeService.changerStatut(demande, StatutDemande.COMMANDEE, "COMMANDE_DA", numero);
        return commande;
    }

    @Transactional
    public void changerStatut(BonCommande commande, StatutCommande nouveau, String action) {
        StatutCommande ancien = commande.getStatut();
        if (ancien != nouveau) {
            commande.setStatut(nouveau);
            auditService.enregistrer(action, commande.getNumero(), ancien, nouveau, null);
        }
    }

    @Transactional
    public void cloturer(BonCommande commande) {
        changerStatut(commande, StatutCommande.CLOTURE, "CLOTURE_BC");
        demandeService.changerStatut(commande.getDemande(), StatutDemande.TERMINEE, "CLOTURE_DA", commande.getNumero());
    }
}
