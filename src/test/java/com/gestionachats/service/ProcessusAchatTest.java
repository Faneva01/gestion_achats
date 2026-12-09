package com.gestionachats.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gestionachats.dto.DemandeForm;
import com.gestionachats.dto.DemandeForm.LigneForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.Scenario;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.DecisionFacture;
import com.gestionachats.model.Facture;
import com.gestionachats.model.StatutFacture;
import com.gestionachats.model.Quarantaine;
import com.gestionachats.model.Reception;
import com.gestionachats.model.StatutCommande;
import com.gestionachats.model.CritereComparaison;
import com.gestionachats.model.Decision;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Produit;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.repository.UtilisateurRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ProcessusAchatTest {

    @Autowired
    private DemandeService demandeService;

    @Autowired
    private ValidationBudgetService validationBudgetService;

    @Autowired
    private TraitementDemandeService traitementService;

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private ComparaisonService comparaisonService;

    @Autowired
    private Scenario scenario;

    @Autowired
    private ApprobationService approbationService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ReceptionService receptionService;

    @Autowired
    private FactureService factureService;

    @Autowired
    private StockService stockService;


    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ProduitRepository produitRepository;

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email).orElseThrow();
    }

    private Produit produit(String code) {
        return produitRepository.findAll().stream().filter(p -> p.getCode().equals(code)).findFirst().orElseThrow();
    }

    private DemandeAchat demandeSoumise(String email, String codeProduit, int quantite, String prix) {
        DemandeForm form = new DemandeForm();
        form.setDirectionId(utilisateur(email).getDirection().getId());
        form.setType(TypeAchat.HORS_MATIERE);
        form.setJustification("Test");
        form.getLignes().add(new LigneForm(produit(codeProduit).getId(), quantite, new BigDecimal(prix)));
        return demandeService.enregistrer(form, true, utilisateur(email));
    }

    @Test
    void leRoleValidateurDependDuMontant() {
        DemandeAchat petite = demandeSoumise("paul@societe.mg", "P-004", 100, "800");
        DemandeAchat grande = demandeSoumise("paul@societe.mg", "P-001", 10, "25000");

        assertThatThrownBy(() -> validationBudgetService.decider(grande.getId(), Decision.APPROUVEE, null, utilisateur("hery@societe.mg")))
                .isInstanceOf(RegleMetierException.class);

        validationBudgetService.decider(petite.getId(), Decision.APPROUVEE, null, utilisateur("hery@societe.mg"));
        validationBudgetService.decider(grande.getId(), Decision.APPROUVEE, null, utilisateur("lalao@societe.mg"));

        assertThat(petite.getStatut()).isEqualTo(StatutDemande.VALIDEE_FINANCE);
        assertThat(grande.getStatut()).isEqualTo(StatutDemande.VALIDEE_FINANCE);
        assertThat(grande.getApprobations()).hasSize(1);
    }

    @Test
    void leCreateurNePeutPasValiderSaPropreDemande() {
        DemandeAchat demande = demandeSoumise("lalao@societe.mg", "P-001", 10, "25000");
        assertThatThrownBy(() -> validationBudgetService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur("lalao@societe.mg")))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("propre demande");
    }

    @Test
    void unRejetExigeUnMotif() {
        DemandeAchat demande = demandeSoumise("paul@societe.mg", "P-004", 10, "800");
        assertThatThrownBy(() -> validationBudgetService.decider(demande.getId(), Decision.REJETEE, " ", utilisateur("hery@societe.mg")))
                .isInstanceOf(RegleMetierException.class);
        validationBudgetService.decider(demande.getId(), Decision.REJETEE, "Hors budget", utilisateur("hery@societe.mg"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.REJETEE);
    }

    @Test
    void uneDemandeDisponibleEnStockEstDispatcheeEtClose() {
        DemandeAchat demande = demandeSoumise("paul@societe.mg", "P-004", 100, "800");
        validationBudgetService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur("hery@societe.mg"));
        int stockAvant = stockService.disponible(produit("P-004"));

        traitementService.dispatcherDepuisLeStock(demande.getId());

        assertThat(demande.getStatut()).isEqualTo(StatutDemande.DISPATCHEE);
        assertThat(stockService.disponible(produit("P-004"))).isEqualTo(stockAvant - 100);
    }

    @Test
    void unDispatchPartielLaisseLeResteAAcheter() {
        DemandeAchat demande = demandeSoumise("paul@societe.mg", "P-001", 10, "25000");
        validationBudgetService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur("lalao@societe.mg"));

        traitementService.dispatcherDepuisLeStock(demande.getId());
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.VALIDEE_FINANCE);
        assertThat(demande.getLignes().get(0).quantiteAAcheter()).isEqualTo(6);

        traitementService.lancerAchat(demande.getId());
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_CONSULTATION);
    }

    @Test
    void aPrixEgalLeFournisseurLePlusRapideEtLePlusSoupleEstPremier() {
        DemandeAchat demande = scenario.demandeEnConsultation("P-005", 2, "900000");
        scenario.saisirProforma(demande, "SOMACOU", "900000", 10, 30);
        scenario.saisirProforma(demande, "SIRAMA", "900000", 7, 45);

        assertThatThrownBy(() -> consultationService.verifierNombreMinimum(demande))
                .isInstanceOf(RegleMetierException.class);

        scenario.saisirProforma(demande, "DISTRIMAD", "855000", 21, 15);
        var proformas = consultationService.proformas(demande);

        var parPrix = comparaisonService.classer(proformas, comparaisonService.criteresParDefaut(false));
        assertThat(parPrix.get(0).proforma().getFournisseur().getNom()).isEqualTo("DISTRIMAD");
        assertThat(parPrix.get(1).proforma().getFournisseur().getNom()).isEqualTo("SIRAMA");

        var parLivraison = comparaisonService.classer(proformas, java.util.List.of(CritereComparaison.DELAI_LIVRAISON));
        assertThat(parLivraison.get(0).proforma().getFournisseur().getNom()).isEqualTo("SIRAMA");
        assertThat(parPrix.get(2).inconvenients()).anyMatch(texte -> texte.contains("sur le total"));

        consultationService.choisirFournisseur(demande.getId(), parPrix.get(1).proforma().getId(), "Livraison rapide");
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_APPROBATION);
        assertThat(demande.getNiveauRequis()).isEqualTo(2);
    }

    @Test
    void lesNiveauxDApprobationSontCumulatifs() {
        DemandeAchat demande = scenario.demandeEnApprobation("P-005", 2, "900000");
        assertThat(demande.getNiveauRequis()).isEqualTo(2);

        assertThatThrownBy(() -> approbationService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur("lalao@societe.mg")))
                .isInstanceOf(RegleMetierException.class);

        approbationService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur("fara@societe.mg"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_APPROBATION);

        approbationService.decider(demande.getId(), Decision.APPROUVEE, null, utilisateur("lalao@societe.mg"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.APPROUVEE);
    }

    @Test
    void laDirectionGeneralePeutApprouverDirectement() {
        DemandeAchat demande = scenario.demandeEnApprobation("MP-001", 5000, "3500");
        assertThat(demande.getNiveauRequis()).isEqualTo(3);

        approbationService.deciderDirectementDG(demande.getId(), Decision.APPROUVEE, "Urgent production", utilisateur("mamy@societe.mg"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.APPROUVEE);
    }

    @Test
    void leBonDeCommandeEngageLeBudgetEtPasseLaDemandeEnCommandee() {
        DemandeAchat demande = scenario.demandeApprouvee("P-005", 2, "900000");
        BigDecimal engageAvant = budgetService.budgetActuel(demande.getDirection()).getMontantEngage();

        BonCommande commande = commandeService.creer(demande.getId(), LocalDate.now().plusDays(5), "Magasin", null);

        assertThat(commande.getFournisseur().getNom()).isEqualTo("SIRAMA");
        assertThat(commande.getLignes()).hasSize(1);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.COMMANDEE);
        assertThat(budgetService.budgetActuel(demande.getDirection()).getMontantEngage())
                .isEqualByComparingTo(engageAvant.add(commande.totalTTC()));
        assertThatThrownBy(() -> commandeService.creer(demande.getId(), LocalDate.now(), null, null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void uneReceptionPartielleGenereBrtEtRalPuisLeRalEstRecalcule() {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        Produit cable = scenario.produit("P-002");
        int stockAvant = stockService.disponible(cable);

        Reception premiere = scenario.receptionner(commande, "BL-1", 6, 2, 0);
        assertThat(stockService.disponible(cable)).isEqualTo(stockAvant + 6);
        assertThat(premiere.getNumeroRetour()).startsWith("BRT-");
        assertThat(premiere.isResteALivrerOuvert()).isTrue();
        assertThat(commande.getLignes().get(0).resteALivrer()).isEqualTo(4);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTION_PARTIELLE);

        Reception seconde = scenario.receptionner(commande, "BL-2", 4, 0, 0);
        assertThat(premiere.isResteALivrerOuvert()).isFalse();
        assertThat(seconde.getNumeroResteALivrer()).isNull();
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTIONNE);
        assertThat(commande.getDemande().getStatut()).isEqualTo(StatutDemande.RECEPTIONNEE);
        assertThat(stockService.disponible(cable)).isEqualTo(stockAvant + 10);
    }

    @Test
    void onNePeutPasAccepterPlusQueLeResteALivrer() {
        BonCommande commande = scenario.commande("P-002", 5, "15000");
        assertThatThrownBy(() -> scenario.receptionner(commande, "BL-1", 6, 0, 0))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void laQuarantaineSeLibereApresEcheanceOuRetourneAuFournisseur() {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 7, 0, 3);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTIONNE);

        Quarantaine lot = receptionService.quarantaines().get(0);
        assertThatThrownBy(() -> receptionService.libererQuarantaine(lot.getId()))
                .isInstanceOf(RegleMetierException.class);

        receptionService.retournerQuarantaine(lot.getId());
        assertThat(lot.getNumeroRetour()).startsWith("BRT-");
        assertThat(commande.getLignes().get(0).resteALivrer()).isEqualTo(3);
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTION_PARTIELLE);
        assertThat(commande.getDemande().getStatut()).isEqualTo(StatutDemande.COMMANDEE);
    }

    @Test
    void uneFactureSansReceptionEstRefusee() {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        assertThatThrownBy(() -> scenario.facturer(commande, "FA-1", 10, "15000"))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void uneFactureConformeEstAPayerEtLesDoublonsSontRefuses() {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 10, 0, 0);

        Facture facture = scenario.facturer(commande, "FA-1", 10, "15200");
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.A_PAYER);
        assertThat(facture.getMontantAPayer()).isEqualByComparingTo(facture.totalTTC());
        assertThatThrownBy(() -> scenario.facturer(commande, "fa-1", 1, "15000"))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unEcartBloqueLaFactureEtLaFinancePaieLesQuantitesAcceptees() {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 8, 2, 0);

        Facture facture = scenario.facturer(commande, "FA-1", 10, "15000");
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.BLOQUEE);

        assertThatThrownBy(() -> factureService.decider(facture.getId(), DecisionFacture.REJETER, "", utilisateur("hery@societe.mg")))
                .isInstanceOf(RegleMetierException.class);
        factureService.decider(facture.getId(), DecisionFacture.PAYER_ACCEPTE, null, utilisateur("hery@societe.mg"));

        assertThat(facture.getStatut()).isEqualTo(StatutFacture.A_PAYER);
        assertThat(facture.getMontantAPayer()).isEqualByComparingTo("144000");
    }

    @Test
    void lesPaiementsPartielsSoldentLaFactureEtPermettentLaCloture() {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 10, 0, 0);
        Facture facture = scenario.facturer(commande, "FA-1", 10, "15000");
        BigDecimal consommeAvant = budgetService.budgetActuel(commande.getDemande().getDirection()).getMontantConsomme();

        assertThat(factureService.peutEtreCloturee(commande)).isFalse();
        factureService.payer(facture.getId(), new BigDecimal("100000"), null, "Virement", "VIR-1", utilisateur("hery@societe.mg"));
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.PARTIELLEMENT_PAYEE);
        assertThatThrownBy(() -> factureService.payer(facture.getId(), new BigDecimal("999999"), null, "Virement", null, utilisateur("hery@societe.mg")))
                .isInstanceOf(RegleMetierException.class);

        factureService.payer(facture.getId(), facture.resteAPayer(), null, "Chèque", "CHQ-2", utilisateur("hery@societe.mg"));
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.SOLDEE);
        assertThat(budgetService.budgetActuel(commande.getDemande().getDirection()).getMontantConsomme())
                .isEqualByComparingTo(consommeAvant.add(new BigDecimal("180000")));

        factureService.cloturer(commande.getId());
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.CLOTURE);
        assertThat(commande.getDemande().getStatut()).isEqualTo(StatutDemande.TERMINEE);
    }
}
