package com.gestionachats.service;

import com.gestionachats.dto.ReceptionForm;
import com.gestionachats.dto.ReceptionForm.LigneForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.EtatQuarantaine;
import com.gestionachats.model.LigneCommande;
import com.gestionachats.model.LigneReception;
import com.gestionachats.model.Produit;
import com.gestionachats.model.Quarantaine;
import com.gestionachats.model.Reception;
import com.gestionachats.model.StatutCommande;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.QuarantaineRepository;
import com.gestionachats.repository.ReceptionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceptionService {

    private final ReceptionRepository receptionRepository;
    private final QuarantaineRepository quarantaineRepository;
    private final CommandeService commandeService;
    private final StockService stockService;
    private final DemandeService demandeService;
    private final AuditService auditService;

    public ReceptionService(ReceptionRepository receptionRepository, QuarantaineRepository quarantaineRepository,
                            CommandeService commandeService, StockService stockService,
                            DemandeService demandeService, AuditService auditService) {
        this.receptionRepository = receptionRepository;
        this.quarantaineRepository = quarantaineRepository;
        this.commandeService = commandeService;
        this.stockService = stockService;
        this.demandeService = demandeService;
        this.auditService = auditService;
    }

    public List<Reception> toutes() {
        return receptionRepository.findAllByOrderByIdDesc();
    }

    public List<Reception> receptionsDe(BonCommande commande) {
        return receptionRepository.findByBonCommandeOrderByIdAsc(commande);
    }

    public Reception trouver(Long id) {
        return receptionRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Bon de réception introuvable"));
    }

    public List<Quarantaine> quarantaines() {
        return quarantaineRepository.findAllByOrderByEtatAscDateEcheanceAsc();
    }

    public List<Quarantaine> quarantainesEnCours() {
        return quarantaines().stream().filter(Quarantaine::estEnCours).toList();
    }

    public ReceptionForm nouveauFormulaire(BonCommande commande) {
        verifierAReceptionner(commande);
        ReceptionForm form = new ReceptionForm();
        for (LigneCommande ligne : commande.getLignes()) {
            if (ligne.resteALivrer() > 0) {
                form.getLignes().add(new LigneForm(ligne.getId(), ligne.getProduit().getDesignation(),
                        ligne.getQuantite(), ligne.resteALivrer()));
            }
        }
        return form;
    }

    @Transactional
    public Reception receptionner(Long commandeId, ReceptionForm form, Utilisateur receptionnaire) {
        BonCommande commande = commandeService.trouver(commandeId);
        verifierAReceptionner(commande);
        verifierFormulaire(commande, form);

        String numero = Numerotation.reference("BR", receptionRepository.count() + 1);
        Reception reception = new Reception(numero, commande, form.getNumeroBL().trim(), receptionnaire);
        reception.setDateLivraison(form.getDateLivraison());
        receptionRepository.save(reception);

        for (LigneForm saisie : form.getLignes()) {
            if (saisie.getQuantiteRecue() > 0) {
                enregistrerLigne(reception, commande.ligne(saisie.getLigneCommandeId()), saisie);
            }
        }
        genererDocuments(commande, reception);
        auditService.enregistrer("RECEPTION", numero, null, "BL " + reception.getNumeroBL(), commande.getNumero());
        mettreAJourStatuts(commande);
        return reception;
    }

    @Transactional
    public void libererQuarantaine(Long quarantaineId) {
        Quarantaine quarantaine = quarantaineEnCours(quarantaineId);
        if (!quarantaine.peutEtreLiberee()) {
            throw new RegleMetierException("La libération n'est possible qu'à partir de l'échéance du "
                    + quarantaine.getDateEcheance());
        }
        LigneCommande ligne = quarantaine.getLigneCommande();
        stockService.libererDeQuarantaine(ligne.getProduit(), quarantaine.getQuantite(), quarantaine.getReception().getNumero());
        ligne.libererQuarantaine(quarantaine.getQuantite());
        quarantaine.setEtat(EtatQuarantaine.LIBEREE);
        auditService.enregistrer("LIBERATION_QUARANTAINE", quarantaine.getReception().getNumero(),
                EtatQuarantaine.EN_QUARANTAINE, EtatQuarantaine.LIBEREE, null);
    }

    @Transactional
    public void retournerQuarantaine(Long quarantaineId) {
        Quarantaine quarantaine = quarantaineEnCours(quarantaineId);
        LigneCommande ligne = quarantaine.getLigneCommande();
        String numeroRetour = prochainNumeroRetour();
        stockService.sortirDeQuarantaine(ligne.getProduit(), quarantaine.getQuantite(), numeroRetour);
        ligne.retournerQuarantaine(quarantaine.getQuantite());
        quarantaine.setEtat(EtatQuarantaine.RETOURNEE);
        quarantaine.setNumeroRetour(numeroRetour);
        auditService.enregistrer("RETOUR_QUARANTAINE", numeroRetour,
                EtatQuarantaine.EN_QUARANTAINE, EtatQuarantaine.RETOURNEE, quarantaine.getMotif());
        mettreAJourStatuts(ligne.getBonCommande());
    }

    private void enregistrerLigne(Reception reception, LigneCommande ligne, LigneForm saisie) {
        reception.ajouterLigne(new LigneReception(reception, ligne, saisie.getQuantiteBL(), saisie.getQuantiteRecue(),
                saisie.getQuantiteAcceptee(), saisie.getQuantiteRefusee(), saisie.getQuantiteQuarantaine(), saisie.getMotif()));
        ligne.enregistrerReception(saisie.getQuantiteRecue(), saisie.getQuantiteAcceptee(),
                saisie.getQuantiteRefusee(), saisie.getQuantiteQuarantaine());

        Produit produit = ligne.getProduit();
        if (saisie.getQuantiteAcceptee() > 0) {
            stockService.entrer(produit, saisie.getQuantiteAcceptee(), reception.getNumero());
        }
        if (saisie.getQuantiteQuarantaine() > 0) {
            stockService.entrerEnQuarantaine(produit, saisie.getQuantiteQuarantaine(), reception.getNumero());
            quarantaineRepository.save(new Quarantaine(reception, ligne, saisie.getQuantiteQuarantaine(),
                    saisie.getMotif(), saisie.getEcheanceQuarantaine()));
        }
        if (saisie.getQuantiteRefusee() > 0) {
            stockService.tracerRetourFournisseur(produit, saisie.getQuantiteRefusee(), reception.getNumero());
        }
    }

    private void genererDocuments(BonCommande commande, Reception reception) {
        if (!reception.lignesRefusees().isEmpty()) {
            reception.setNumeroRetour(prochainNumeroRetour());
        }
        receptionsDe(commande).forEach(Reception::fermerResteALivrer);
        if (!commande.estEntierementLivre()) {
            reception.ouvrirResteALivrer(Numerotation.reference("RAL", receptionRepository.countByNumeroResteALivrerIsNotNull() + 1));
        }
    }

    private void mettreAJourStatuts(BonCommande commande) {
        if (commande.estEntierementLivre()) {
            commandeService.changerStatut(commande, StatutCommande.RECEPTIONNE, "RECEPTION_COMPLETE");
            if (commande.getDemande().getStatut() == StatutDemande.COMMANDEE) {
                demandeService.changerStatut(commande.getDemande(), StatutDemande.RECEPTIONNEE, "RECEPTION_DA", commande.getNumero());
            }
        } else {
            commandeService.changerStatut(commande, StatutCommande.RECEPTION_PARTIELLE, "RECEPTION_PARTIELLE");
            if (commande.getDemande().getStatut() == StatutDemande.RECEPTIONNEE) {
                demandeService.changerStatut(commande.getDemande(), StatutDemande.COMMANDEE, "RETOUR_QUARANTAINE", commande.getNumero());
            }
        }
    }

    private String prochainNumeroRetour() {
        long nombre = receptionRepository.countByNumeroRetourIsNotNull()
                + quarantaineRepository.countByEtat(EtatQuarantaine.RETOURNEE);
        return Numerotation.reference("BRT", nombre + 1);
    }

    private Quarantaine quarantaineEnCours(Long id) {
        Quarantaine quarantaine = quarantaineRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Quarantaine introuvable"));
        if (!quarantaine.estEnCours()) {
            throw new RegleMetierException("Ce lot a déjà été traité");
        }
        return quarantaine;
    }

    private void verifierAReceptionner(BonCommande commande) {
        if (commande.getStatut() != StatutCommande.ENVOYE && commande.getStatut() != StatutCommande.RECEPTION_PARTIELLE) {
            throw new RegleMetierException("Le BC " + commande.getNumero() + " n'attend plus de livraison");
        }
    }

    private void verifierFormulaire(BonCommande commande, ReceptionForm form) {
        if (form.getNumeroBL() == null || form.getNumeroBL().isBlank()) {
            throw new RegleMetierException("Le numéro du bon de livraison (BL) est obligatoire");
        }
        if (form.getLignes().stream().allMatch(ligne -> ligne.getQuantiteRecue() == 0)) {
            throw new RegleMetierException("Saisissez au moins une quantité reçue");
        }
        for (LigneForm saisie : form.getLignes()) {
            LigneCommande ligne = commande.ligne(saisie.getLigneCommandeId());
            String produit = ligne.getProduit().getDesignation();
            if (saisie.getQuantiteRecue() < 0 || saisie.getQuantiteAcceptee() < 0
                    || saisie.getQuantiteRefusee() < 0 || saisie.getQuantiteQuarantaine() < 0) {
                throw new RegleMetierException("Les quantités ne peuvent pas être négatives (" + produit + ")");
            }
            if (!saisie.estControlee()) {
                throw new RegleMetierException("Reçu = accepté + refusé + quarantaine n'est pas respecté pour " + produit);
            }
            if (saisie.getQuantiteAcceptee() + saisie.getQuantiteQuarantaine() > ligne.resteALivrer()) {
                throw new RegleMetierException("Accepté + quarantaine dépasse le reste à livrer ("
                        + ligne.resteALivrer() + ") pour " + produit + " : le surplus doit être refusé");
            }
            if (saisie.getQuantiteRefusee() + saisie.getQuantiteQuarantaine() > 0
                    && (saisie.getMotif() == null || saisie.getMotif().isBlank())) {
                throw new RegleMetierException("Indiquez le motif du refus ou de la quarantaine pour " + produit);
            }
            if (saisie.getQuantiteQuarantaine() > 0 && saisie.getEcheanceQuarantaine() == null) {
                throw new RegleMetierException("Indiquez l'échéance de remplacement pour la quarantaine de " + produit);
            }
        }
    }
}
