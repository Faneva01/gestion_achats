package com.gestionachats;

import com.gestionachats.dto.DemandeForm;
import com.gestionachats.dto.DemandeForm.LigneForm;
import com.gestionachats.dto.ProformaForm;
import com.gestionachats.model.Decision;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Produit;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.repository.UtilisateurRepository;
import com.gestionachats.model.BonCommande;
import com.gestionachats.dto.ReceptionForm;
import com.gestionachats.model.Reception;
import com.gestionachats.dto.FactureForm;
import com.gestionachats.model.Facture;
import com.gestionachats.service.ApprobationService;
import com.gestionachats.service.FactureService;
import com.gestionachats.service.ReceptionService;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.ConsultationService;
import com.gestionachats.service.DemandeService;
import com.gestionachats.service.TraitementDemandeService;
import com.gestionachats.service.ValidationBudgetService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class Scenario {

    private final DemandeService demandeService;
    private final ValidationBudgetService validationBudgetService;
    private final TraitementDemandeService traitementService;
    private final ConsultationService consultationService;
    private final ApprobationService approbationService;
    private final CommandeService commandeService;
    private final ReceptionService receptionService;
    private final FactureService factureService;
    private final UtilisateurRepository utilisateurRepository;
    private final ProduitRepository produitRepository;
    private final FournisseurRepository fournisseurRepository;

    public Scenario(DemandeService demandeService, ValidationBudgetService validationBudgetService,
                    TraitementDemandeService traitementService, ConsultationService consultationService,
                    ApprobationService approbationService, CommandeService commandeService,
                    ReceptionService receptionService, FactureService factureService,
                    UtilisateurRepository utilisateurRepository, ProduitRepository produitRepository,
                    FournisseurRepository fournisseurRepository) {
        this.demandeService = demandeService;
        this.validationBudgetService = validationBudgetService;
        this.traitementService = traitementService;
        this.consultationService = consultationService;
        this.approbationService = approbationService;
        this.commandeService = commandeService;
        this.receptionService = receptionService;
        this.factureService = factureService;
        this.utilisateurRepository = utilisateurRepository;
        this.produitRepository = produitRepository;
        this.fournisseurRepository = fournisseurRepository;
    }

    public Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email).orElseThrow();
    }

    public Produit produit(String code) {
        return produitRepository.findAll().stream().filter(p -> p.getCode().equals(code)).findFirst().orElseThrow();
    }

    public DemandeAchat demandeSoumise(String email, String codeProduit, int quantite, String prix) {
        DemandeForm form = new DemandeForm();
        form.setDirectionId(utilisateur(email).getDirection().getId());
        form.setType(produit(codeProduit).getType());
        form.setJustification("Besoin de test");
        form.getLignes().add(new LigneForm(produit(codeProduit).getId(), quantite, new BigDecimal(prix)));
        return demandeService.enregistrer(form, true, utilisateur(email));
    }

    public DemandeAchat demandeEnConsultation(String codeProduit, int quantite, String prix) {
        String email = produit(codeProduit).getType() == TypeAchat.MATIERE_PREMIERE ? "jean@societe.mg" : "paul@societe.mg";
        DemandeAchat demande = demandeSoumise(email, codeProduit, quantite, prix);
        String validateur = demande.montantEstime().compareTo(new BigDecimal("100000")) <= 0 ? "hery@societe.mg" : "lalao@societe.mg";
        validationBudgetService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur(validateur));
        traitementService.lancerAchat(demande.getId());
        return demande;
    }

    public void saisirProforma(DemandeAchat demande, String fournisseur, String prix, int livraison, int paiement) {
        ProformaForm form = consultationService.nouveauFormulaire(demande);
        form.setFournisseurId(fournisseurRepository.findAll().stream()
                .filter(f -> f.getNom().equals(fournisseur)).findFirst().orElseThrow().getId());
        form.setNumero("PF-" + fournisseur);
        form.setDelaiLivraison(livraison);
        form.setDelaiPaiement(paiement);
        form.getPrix().forEach(ligne -> ligne.setPrixUnitaire(new BigDecimal(prix)));
        consultationService.enregistrer(demande.getId(), form);
    }

    public DemandeAchat demandeAvecTroisProformas(String codeProduit, int quantite, String prix) {
        DemandeAchat demande = demandeEnConsultation(codeProduit, quantite, prix);
        saisirProforma(demande, "SOMACOU", prix, 10, 30);
        saisirProforma(demande, "SIRAMA", prix, 7, 45);
        saisirProforma(demande, "DISTRIMAD", new BigDecimal(prix).multiply(new BigDecimal("0.95")).toPlainString(), 21, 15);
        return demande;
    }

    public DemandeAchat demandeEnApprobation(String codeProduit, int quantite, String prix) {
        DemandeAchat demande = demandeAvecTroisProformas(codeProduit, quantite, prix);
        Long sirama = consultationService.proformas(demande).get(1).getId();
        consultationService.choisirFournisseur(demande.getId(), sirama, "Livraison rapide");
        return demande;
    }

    public DemandeAchat demandeApprouvee(String codeProduit, int quantite, String prix) {
        DemandeAchat demande = demandeEnApprobation(codeProduit, quantite, prix);
        approbationService.deciderDirectementDG(demande.getId(), Decision.APPROUVEE, null, utilisateur("mamy@societe.mg"));
        return demande;
    }

    public BonCommande commande(String codeProduit, int quantite, String prix) {
        DemandeAchat demande = demandeApprouvee(codeProduit, quantite, prix);
        return commandeService.creer(demande.getId(), LocalDate.now().plusDays(7), "Magasin central", null);
    }

    public Reception receptionner(BonCommande commande, String numeroBL, int acceptee, int refusee, int quarantaine) {
        ReceptionForm form = receptionService.nouveauFormulaire(commande);
        form.setNumeroBL(numeroBL);
        ReceptionForm.LigneForm ligne = form.getLignes().get(0);
        ligne.setQuantiteBL(acceptee + refusee + quarantaine);
        ligne.setQuantiteRecue(acceptee + refusee + quarantaine);
        ligne.setQuantiteAcceptee(acceptee);
        ligne.setQuantiteRefusee(refusee);
        ligne.setQuantiteQuarantaine(quarantaine);
        if (refusee + quarantaine > 0) {
            ligne.setMotif("Défectueux");
            ligne.setEcheanceQuarantaine(LocalDate.now().plusDays(30));
        }
        return receptionService.receptionner(commande.getId(), form, utilisateur("tiana@societe.mg"));
    }

    public Facture facturer(BonCommande commande, String numero, int quantite, String prix) {
        FactureForm form = factureService.nouveauFormulaire(commande);
        form.setNumero(numero);
        form.getLignes().get(0).setQuantite(quantite);
        form.getLignes().get(0).setPrixUnitaire(new BigDecimal(prix));
        return factureService.enregistrer(commande.getId(), form);
    }
}
