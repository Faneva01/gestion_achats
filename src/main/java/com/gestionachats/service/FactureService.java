package com.gestionachats.service;

import com.gestionachats.dto.FactureForm;
import com.gestionachats.dto.FactureForm.LigneForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.DecisionFacture;
import com.gestionachats.model.Facture;
import com.gestionachats.model.LigneCommande;
import com.gestionachats.model.LigneFacture;
import com.gestionachats.model.StatutCommande;
import com.gestionachats.model.StatutFacture;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.FactureRepository;
import com.gestionachats.model.Paiement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FactureService {

    private final FactureRepository factureRepository;
    private final CommandeService commandeService;
    private final ReceptionService receptionService;
    private final ParametreService parametreService;
    private final BudgetService budgetService;
    private final AuditService auditService;

    public FactureService(FactureRepository factureRepository, CommandeService commandeService,
                          ReceptionService receptionService, ParametreService parametreService,
                          BudgetService budgetService, AuditService auditService) {
        this.factureRepository = factureRepository;
        this.commandeService = commandeService;
        this.receptionService = receptionService;
        this.parametreService = parametreService;
        this.budgetService = budgetService;
        this.auditService = auditService;
    }

    public List<Facture> toutes() {
        return factureRepository.findAllByOrderByIdDesc();
    }

    public List<Facture> parStatut(StatutFacture statut) {
        return factureRepository.findByStatutOrderByIdAsc(statut);
    }

    public List<Facture> facturesDe(BonCommande commande) {
        return factureRepository.findByBonCommandeOrderByIdAsc(commande);
    }

    public List<BonCommande> commandesAFacturer() {
        return commandeService.toutes().stream()
                .filter(commande -> commande.getStatut() != StatutCommande.ENVOYE)
                .filter(BonCommande::resteAFacturer)
                .toList();
    }

    public Facture trouver(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Facture introuvable"));
    }

    public FactureForm nouveauFormulaire(BonCommande commande) {
        verifierReceptionExiste(commande);
        FactureForm form = new FactureForm();
        form.setDateEcheance(form.getDateFacture().plusDays(commande.getDelaiPaiement()));
        for (LigneCommande ligne : commande.getLignes()) {
            form.getLignes().add(new LigneForm(ligne.getId(), ligne.getProduit().getDesignation(),
                    ligne.quantiteAFacturer(), ligne.getPrixUnitaire(), ligne.getTauxTva()));
        }
        return form;
    }

    @Transactional
    public Facture enregistrer(Long commandeId, FactureForm form) {
        BonCommande commande = commandeService.trouver(commandeId);
        verifierReceptionExiste(commande);
        verifierFormulaire(commande, form);

        Facture facture = new Facture(form.getNumero().trim(), commande);
        facture.setDateFacture(form.getDateFacture());
        facture.setDateEcheance(form.getDateEcheance());
        BigDecimal tolerance = parametreService.tolerancePrixPourcent();
        for (LigneForm saisie : form.getLignes()) {
            if (saisie.getQuantite() > 0) {
                LigneFacture ligne = new LigneFacture(facture, commande.ligne(saisie.getLigneCommandeId()),
                        saisie.getQuantite(), saisie.getPrixUnitaire());
                ligne.controler(tolerance);
                facture.ajouterLigne(ligne);
            }
        }

        if (facture.estConforme()) {
            accepter(facture, facture.totalTTC(), false);
        } else {
            facture.setStatut(StatutFacture.BLOQUEE);
        }
        factureRepository.save(facture);
        auditService.enregistrer("SAISIE_FACTURE", facture.getNumero(), null, facture.getStatut(), commande.getNumero());
        return facture;
    }

    @Transactional
    public void decider(Long factureId, DecisionFacture decision, String motif, Utilisateur utilisateur) {
        Facture facture = trouver(factureId);
        if (facture.getStatut() != StatutFacture.BLOQUEE) {
            throw new RegleMetierException("Seule une facture bloquée attend une décision");
        }
        if (decision != DecisionFacture.PAYER_ACCEPTE && (motif == null || motif.isBlank())) {
            throw new RegleMetierException("Le motif est obligatoire pour une exception ou un rejet");
        }

        facture.setDecision(decision);
        facture.setMotifDecision(motif);
        switch (decision) {
            case PAYER_ACCEPTE -> accepter(facture, facture.montantPayableAccepte(), true);
            case EXCEPTION -> accepter(facture, facture.totalTTC(), false);
            case REJETER -> facture.setStatut(StatutFacture.REJETEE);
        }
        auditService.enregistrer("DECISION_FACTURE", facture.getNumero(), StatutFacture.BLOQUEE,
                facture.getStatut(), decision.getLibelle() + (motif == null ? "" : " — " + motif));
    }

    @Transactional
    public void payer(Long factureId, BigDecimal montant, LocalDate date, String mode, String reference,
                      Utilisateur utilisateur) {
        Facture facture = trouver(factureId);
        if (!facture.estPayable()) {
            throw new RegleMetierException("La facture " + facture.getNumero() + " n'est pas à payer");
        }
        if (montant == null || montant.signum() <= 0 || montant.compareTo(facture.resteAPayer()) > 0) {
            throw new RegleMetierException("Le montant doit être compris entre 0 et le reste à payer ("
                    + facture.resteAPayer().toPlainString() + " Ar)");
        }

        StatutFacture ancien = facture.getStatut();
        facture.ajouterPaiement(new Paiement(facture, montant, date == null ? LocalDate.now() : date, mode, reference, utilisateur));
        facture.setStatut(facture.resteAPayer().signum() == 0 ? StatutFacture.SOLDEE : StatutFacture.PARTIELLEMENT_PAYEE);
        budgetService.consommer(facture.getBonCommande().getDemande().getDirection(), montant);
        auditService.enregistrer("PAIEMENT", facture.getNumero(), ancien, facture.getStatut(),
                montant.toPlainString() + " Ar " + (mode == null ? "" : mode));
    }

    public boolean peutEtreCloturee(BonCommande commande) {
        List<Facture> factures = facturesDe(commande);
        return commande.getStatut() == StatutCommande.RECEPTIONNE
                && !commande.resteAFacturer()
                && !factures.isEmpty()
                && factures.stream().allMatch(Facture::estTraitee);
    }

    @Transactional
    public void cloturer(Long commandeId) {
        BonCommande commande = commandeService.trouver(commandeId);
        if (!peutEtreCloturee(commande)) {
            throw new RegleMetierException("Clôture impossible : la commande doit être réceptionnée, facturée et soldée");
        }
        commandeService.cloturer(commande);
    }

    private void accepter(Facture facture, BigDecimal montant, boolean seulementAccepte) {
        for (LigneFacture ligne : facture.getLignes()) {
            ligne.getLigneCommande().facturer(seulementAccepte ? ligne.quantitePayable() : ligne.getQuantite());
        }
        facture.setMontantAPayer(montant);
        facture.setStatut(StatutFacture.A_PAYER);
    }

    private void verifierReceptionExiste(BonCommande commande) {
        if (receptionService.receptionsDe(commande).isEmpty()) {
            throw new RegleMetierException("Facture refusée : aucun bon de réception pour le " + commande.getNumero());
        }
    }

    private void verifierFormulaire(BonCommande commande, FactureForm form) {
        if (form.getNumero() == null || form.getNumero().isBlank()) {
            throw new RegleMetierException("Le numéro de facture du fournisseur est obligatoire");
        }
        if (factureRepository.existsByFournisseurAndNumeroIgnoreCase(commande.getFournisseur(), form.getNumero().trim())) {
            throw new RegleMetierException("Doublon : la facture " + form.getNumero().trim() + " de "
                    + commande.getFournisseur().getNom() + " est déjà enregistrée");
        }
        if (form.getLignes().stream().allMatch(ligne -> ligne.getQuantite() <= 0)) {
            throw new RegleMetierException("Saisissez au moins une ligne facturée");
        }
        for (LigneForm ligne : form.getLignes()) {
            if (ligne.getQuantite() > 0 && (ligne.getPrixUnitaire() == null || ligne.getPrixUnitaire().signum() <= 0)) {
                throw new RegleMetierException("Le prix unitaire est obligatoire pour " + ligne.getProduit());
            }
        }
    }
}
