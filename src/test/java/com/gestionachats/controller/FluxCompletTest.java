package com.gestionachats.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gestionachats.model.BonCommande;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Direction;
import com.gestionachats.model.Facture;
import com.gestionachats.model.Fournisseur;
import com.gestionachats.model.LigneCommande;
import com.gestionachats.model.Produit;
import com.gestionachats.model.Quarantaine;
import com.gestionachats.model.Reception;
import com.gestionachats.model.StatutCommande;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.StatutFacture;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.repository.ReclamationRepository;
import com.gestionachats.service.BudgetService;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.ConsultationService;
import com.gestionachats.service.DemandeService;
import com.gestionachats.service.FactureService;
import com.gestionachats.service.ReceptionService;
import com.gestionachats.service.StockService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/**
 * Flux complet du README, joué à travers les vrais formulaires HTTP, chaque étape par le compte du bon rôle.
 * Mêmes étapes que le script manuel SCRIPT_TEST.md.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxCompletTest {

    private static final BigDecimal TOTAL_TTC = new BigDecimal("1593600");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDetailsService utilisateurs;

    @Autowired
    private DemandeService demandeService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private ReceptionService receptionService;

    @Autowired
    private FactureService factureService;

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private StockService stockService;

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private ProduitRepository produitRepository;

    @Autowired
    private FournisseurRepository fournisseurRepository;

    @Autowired
    private DirectionRepository directionRepository;

    @Autowired
    private ReclamationRepository reclamationRepository;

    @Test
    void fluxCompletAvecTousLesCas() throws Exception {
        Produit flash = produit("P-001");
        Produit ecran = produit("P-005");
        Direction it = direction("IT");
        BigDecimal engageAvant = budgetService.budgetActuel(it).getMontantEngage();
        BigDecimal consommeAvant = budgetService.budgetActuel(it).getMontantConsomme();
        assertThat(stockService.disponible(flash)).isEqualTo(4);
        assertThat(stockService.disponible(ecran)).isZero();

        // 1. Paul crée la demande : 10 flash disks à 30 000 et 2 écrans à 600 000 (1 500 000 Ar)
        String url = poster("paul@societe.mg", post("/demandes")
                .param("directionId", it.getId().toString())
                .param("type", "HORS_MATIERE")
                .param("justification", "Équipement des nouveaux postes")
                .param("lignes[0].produitId", flash.getId().toString())
                .param("lignes[0].quantite", "10")
                .param("lignes[0].prixEstime", "30000")
                .param("lignes[1].produitId", ecran.getId().toString())
                .param("lignes[1].quantite", "2")
                .param("lignes[1].prixEstime", "600000")
                .param("soumettre", "true"));
        DemandeAchat demande = demandeService.trouver(idDans(url));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.SOUMISE);

        // 2. Hery (chef comptable) ne peut pas valider plus de 100 000 Ar : c'est Lalao (DF) qui valide
        poster("hery@societe.mg", post("/finance/validations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.SOUMISE);
        poster("lalao@societe.mg", post("/finance/validations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.VALIDEE_FINANCE);

        // 3. Jean sert les 4 flash disks du stock, puis lance l'achat du reste (6 flash disks et 2 écrans)
        poster("jean@societe.mg", post("/achat/demandes/" + demande.getId() + "/dispatcher"));
        assertThat(stockService.disponible(flash)).isZero();
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.VALIDEE_FINANCE);
        poster("jean@societe.mg", post("/achat/demandes/" + demande.getId() + "/lancer-achat"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_CONSULTATION);

        // 4. Jean saisit 3 pro-formas et choisit SIRAMA : 1 593 600 Ar TTC, donc niveaux N1 et N2
        saisirProforma(demande, "SOMACOU", "29000", "620000", "10");
        saisirProforma(demande, "SIRAMA", "28000", "580000", "5");
        saisirProforma(demande, "DISTRIMAD", "31000", "600000", "3");
        mockMvc.perform(get("/achat/consultations/" + demande.getId() + "/comparaison").with(en("jean@societe.mg")))
                .andExpect(status().isOk());
        poster("jean@societe.mg", post("/achat/consultations/" + demande.getId() + "/choix")
                .param("proformaId", proformaDe(demande, "SIRAMA").toString()).param("justification", "Meilleur prix"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_APPROBATION);
        assertThat(demande.getNiveauRequis()).isEqualTo(2);

        // 5. Approbation cumulative : la DF ne peut pas passer avant le N1, Fara (N1) puis Lalao (N2)
        poster("lalao@societe.mg", post("/approbations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_APPROBATION);
        poster("fara@societe.mg", post("/approbations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_APPROBATION);
        poster("lalao@societe.mg", post("/approbations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.APPROUVEE);

        // 6. Jean crée le bon de commande : le budget est engagé
        url = poster("jean@societe.mg", post("/commandes/nouvelle/" + demande.getId())
                .param("dateLivraisonPrevue", LocalDate.now().plusDays(7).toString())
                .param("adresseLivraison", "Magasin central"));
        BonCommande commande = commandeService.trouver(idDans(url));
        LigneCommande ligneFlash = ligneDe(commande, flash);
        LigneCommande ligneEcran = ligneDe(commande, ecran);
        assertThat(ligneFlash.getQuantite()).isEqualTo(6);
        assertThat(ligneEcran.getQuantite()).isEqualTo(2);
        assertThat(commande.totalTTC()).isEqualByComparingTo(TOTAL_TTC);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.COMMANDEE);
        assertThat(budgetService.budgetActuel(it).getMontantEngage()).isEqualByComparingTo(engageAvant.add(TOTAL_TTC));

        // 7a. Tiana reçoit une 1re livraison : 2 flash disks refusés, 1 écran en quarantaine, le reste à livrer est ouvert
        poster("tiana@societe.mg", post("/receptions/nouvelle/" + commande.getId())
                .param("numeroBL", "BL-SIR-001")
                .param("dateLivraison", LocalDate.now().toString())
                .param("lignes[0].ligneCommandeId", ligneFlash.getId().toString())
                .param("lignes[0].quantiteBL", "6")
                .param("lignes[0].quantiteRecue", "6")
                .param("lignes[0].quantiteAcceptee", "4")
                .param("lignes[0].quantiteRefusee", "2")
                .param("lignes[0].quantiteQuarantaine", "0")
                .param("lignes[0].motif", "Défectueux")
                .param("lignes[1].ligneCommandeId", ligneEcran.getId().toString())
                .param("lignes[1].quantiteBL", "2")
                .param("lignes[1].quantiteRecue", "1")
                .param("lignes[1].quantiteAcceptee", "0")
                .param("lignes[1].quantiteRefusee", "0")
                .param("lignes[1].quantiteQuarantaine", "1")
                .param("lignes[1].motif", "Non conforme mais acceptable")
                .param("lignes[1].echeanceQuarantaine", LocalDate.now().toString()));
        Reception premiere = receptionService.receptionsDe(commande).get(0);
        assertThat(premiere.getNumeroRetour()).startsWith("BRT-");
        assertThat(premiere.getNumeroResteALivrer()).startsWith("RAL-");
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTION_PARTIELLE);
        assertThat(ligneFlash.resteALivrer()).isEqualTo(2);
        assertThat(ligneEcran.resteALivrer()).isEqualTo(1);
        assertThat(stockService.disponible(flash)).isEqualTo(4);
        assertThat(stockService.disponible(ecran)).isZero();

        // 7b. Jean envoie une réclamation au fournisseur pour les flash disks refusés
        long reclamationsAvant = reclamationRepository.count();
        poster("jean@societe.mg", post("/reclamations/nouvelle/" + commande.getId() + "/" + ligneFlash.getId())
                .param("destinataire", "vente@sirama.mg")
                .param("objet", "Réclamation " + commande.getNumero())
                .param("motif", "Défectueux")
                .param("quantite", "2")
                .param("message", "2 flash disks défectueux refusés à la réception. Merci de les remplacer."));
        assertThat(reclamationRepository.count()).isEqualTo(reclamationsAvant + 1);

        // 7c. Tiana libère l'écran en quarantaine (échéance atteinte) : il entre en stock
        Quarantaine lot = receptionService.quarantainesEnCours().get(0);
        poster("tiana@societe.mg", post("/stock/quarantaine/" + lot.getId() + "/liberer"));
        assertThat(stockService.disponible(ecran)).isEqualTo(1);
        assertThat(ligneEcran.resteALivrer()).isEqualTo(1);

        // 7d. 2e livraison : le reste à livrer est reçu, la commande est complète
        poster("tiana@societe.mg", post("/receptions/nouvelle/" + commande.getId())
                .param("numeroBL", "BL-SIR-002")
                .param("dateLivraison", LocalDate.now().toString())
                .param("lignes[0].ligneCommandeId", ligneFlash.getId().toString())
                .param("lignes[0].quantiteBL", "2")
                .param("lignes[0].quantiteRecue", "2")
                .param("lignes[0].quantiteAcceptee", "2")
                .param("lignes[1].ligneCommandeId", ligneEcran.getId().toString())
                .param("lignes[1].quantiteBL", "1")
                .param("lignes[1].quantiteRecue", "1")
                .param("lignes[1].quantiteAcceptee", "1"));
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTIONNE);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.RECEPTIONNEE);
        assertThat(stockService.disponible(flash)).isEqualTo(6);
        assertThat(stockService.disponible(ecran)).isEqualTo(2);

        // 8a. Jean saisit une facture de 8 flash disks alors que 6 ont été acceptés : elle est bloquée
        url = poster("jean@societe.mg", post("/factures/nouvelle/" + commande.getId())
                .param("numero", "FA-SIR-001")
                .param("dateFacture", LocalDate.now().toString())
                .param("dateEcheance", LocalDate.now().plusDays(30).toString())
                .param("lignes[0].ligneCommandeId", ligneFlash.getId().toString())
                .param("lignes[0].quantite", "8")
                .param("lignes[0].prixUnitaire", "28000")
                .param("lignes[1].ligneCommandeId", ligneEcran.getId().toString())
                .param("lignes[1].quantite", "2")
                .param("lignes[1].prixUnitaire", "580000"));
        Facture facture = factureService.trouver(idDans(url));
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.BLOQUEE);

        // 8b. Lalao (DF) décide de ne payer que les quantités acceptées
        poster("lalao@societe.mg", post("/factures/" + facture.getId() + "/decision").param("decision", "PAYER_ACCEPTE"));
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.A_PAYER);
        assertThat(facture.resteAPayer()).isEqualByComparingTo(TOTAL_TTC);

        // 9. Hery paie en deux fois : le budget est consommé
        payer(facture, "1000000");
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.PARTIELLEMENT_PAYEE);
        payer(facture, "593600");
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.SOLDEE);
        assertThat(budgetService.budgetActuel(it).getMontantConsomme()).isEqualByComparingTo(consommeAvant.add(TOTAL_TTC));

        // 10. Jean clôture : le BC est clôturé et la demande terminée
        poster("jean@societe.mg", post("/commandes/" + commande.getId() + "/cloturer"));
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.CLOTURE);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.TERMINEE);
    }

    @Test
    void demandeRejeteeAuBudget() throws Exception {
        DemandeAchat demande = demandeSoumise(produit("P-004"), "20", "1000");

        poster("hery@societe.mg", post("/finance/validations/" + demande.getId())
                .param("decision", "REJETEE").param("motif", "Achat non prioritaire"));

        assertThat(demande.getStatut()).isEqualTo(StatutDemande.REJETEE);
    }

    @Test
    void demandeEntierementServieParLeStock() throws Exception {
        Produit ramette = produit("P-003");
        int stockAvant = stockService.disponible(ramette);
        DemandeAchat demande = demandeSoumise(ramette, "5", "20000");

        poster("hery@societe.mg", post("/finance/validations/" + demande.getId()).param("decision", "APPROUVEE"));
        poster("jean@societe.mg", post("/achat/demandes/" + demande.getId() + "/dispatcher"));

        assertThat(demande.getStatut()).isEqualTo(StatutDemande.DISPATCHEE);
        assertThat(stockService.disponible(ramette)).isEqualTo(stockAvant - 5);
    }

    private DemandeAchat demandeSoumise(Produit produit, String quantite, String prix) throws Exception {
        String url = poster("paul@societe.mg", post("/demandes")
                .param("directionId", direction("IT").getId().toString())
                .param("type", "HORS_MATIERE")
                .param("justification", "Fournitures de bureau")
                .param("lignes[0].produitId", produit.getId().toString())
                .param("lignes[0].quantite", quantite)
                .param("lignes[0].prixEstime", prix)
                .param("soumettre", "true"));
        DemandeAchat demande = demandeService.trouver(idDans(url));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.SOUMISE);
        return demande;
    }

    private void saisirProforma(DemandeAchat demande, String fournisseur, String prixFlash, String prixEcran, String delai)
            throws Exception {
        poster("jean@societe.mg", post("/achat/consultations/" + demande.getId() + "/proformas")
                .param("fournisseurId", fournisseur(fournisseur).getId().toString())
                .param("numero", "PF-" + fournisseur)
                .param("dateProforma", LocalDate.now().toString())
                .param("delaiLivraison", delai)
                .param("delaiPaiement", "30")
                .param("qualite", "4")
                .param("prix[0].ligneDemandeId", demande.getLignes().get(0).getId().toString())
                .param("prix[0].prixUnitaire", prixFlash)
                .param("prix[1].ligneDemandeId", demande.getLignes().get(1).getId().toString())
                .param("prix[1].prixUnitaire", prixEcran));
    }

    private void payer(Facture facture, String montant) throws Exception {
        poster("hery@societe.mg", post("/factures/" + facture.getId() + "/paiement")
                .param("montant", montant).param("mode", "Virement").param("date", LocalDate.now().toString()));
    }

    private String poster(String email, MockHttpServletRequestBuilder requete) throws Exception {
        return mockMvc.perform(requete.with(en(email)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
    }

    private RequestPostProcessor en(String email) {
        return user(utilisateurs.loadUserByUsername(email));
    }

    private Long idDans(String url) {
        return Long.valueOf(url.replaceAll(".*/(\\d+)$", "$1"));
    }

    private Produit produit(String code) {
        return produitRepository.findAll().stream().filter(p -> p.getCode().equals(code)).findFirst().orElseThrow();
    }

    private Direction direction(String code) {
        return directionRepository.findAll().stream().filter(d -> d.getCode().equals(code)).findFirst().orElseThrow();
    }

    private Fournisseur fournisseur(String nom) {
        return fournisseurRepository.findAll().stream().filter(f -> f.getNom().equals(nom)).findFirst().orElseThrow();
    }

    private LigneCommande ligneDe(BonCommande commande, Produit produit) {
        return commande.getLignes().stream().filter(l -> l.getProduit().equals(produit)).findFirst().orElseThrow();
    }

    private Long proformaDe(DemandeAchat demande, String nomFournisseur) {
        return consultationService.proformas(demande).stream()
                .filter(proforma -> proforma.getFournisseur().getNom().equals(nomFournisseur))
                .findFirst().orElseThrow().getId();
    }
}
