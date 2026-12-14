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
import com.gestionachats.model.Produit;
import com.gestionachats.model.StatutCommande;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.StatutFacture;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.service.BudgetService;
import com.gestionachats.service.CommandeService;
import com.gestionachats.service.ConsultationService;
import com.gestionachats.service.DemandeService;
import com.gestionachats.service.FactureService;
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
 * Flux normal complet, joué à travers les vrais formulaires HTTP, chaque étape par le compte du bon rôle.
 * Mêmes étapes que le script manuel SCRIPT_TEST.md.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxCompletTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDetailsService utilisateurs;

    @Autowired
    private DemandeService demandeService;

    @Autowired
    private CommandeService commandeService;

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

    @Test
    void duBesoinJusquALaClotureDeLaDemande() throws Exception {
        Produit cable = produitRepository.findAll().stream().filter(p -> p.getCode().equals("P-002")).findFirst().orElseThrow();
        Direction it = directionRepository.findAll().stream().filter(d -> d.getCode().equals("IT")).findFirst().orElseThrow();
        int stockAvant = stockService.disponible(cable);
        BigDecimal engageAvant = budgetService.budgetActuel(it).getMontantEngage();
        BigDecimal consommeAvant = budgetService.budgetActuel(it).getMontantConsomme();

        // 1. Paul (demandeur IT) crée et soumet la demande : 10 câbles USB-C à 15 000 Ar
        String url = poster("paul@societe.mg", post("/demandes")
                .param("directionId", it.getId().toString())
                .param("type", "HORS_MATIERE")
                .param("justification", "Câbles pour la salle de réunion")
                .param("lignes[0].produitId", cable.getId().toString())
                .param("lignes[0].quantite", "10")
                .param("lignes[0].prixEstime", "15000")
                .param("soumettre", "true"));
        DemandeAchat demande = demandeService.trouver(idDans(url));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.SOUMISE);

        // 2. Lalao (DF) valide le budget : 150 000 Ar > 100 000 Ar
        poster("lalao@societe.mg", post("/finance/validations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.VALIDEE_FINANCE);

        // 3. Jean (responsable achat) : pas de câble en stock, il lance l'achat
        poster("jean@societe.mg", post("/achat/demandes/" + demande.getId() + "/lancer-achat"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_CONSULTATION);

        // 4. Jean saisit 3 pro-formas, compare et choisit le moins cher (SIRAMA)
        String ligneDemande = demande.getLignes().get(0).getId().toString();
        saisirProforma(demande, ligneDemande, "SOMACOU", "15000", "10");
        saisirProforma(demande, ligneDemande, "SIRAMA", "14500", "5");
        saisirProforma(demande, ligneDemande, "DISTRIMAD", "16000", "3");
        mockMvc.perform(get("/achat/consultations/" + demande.getId() + "/comparaison").with(en("jean@societe.mg")))
                .andExpect(status().isOk());
        Long proformaSirama = proformaDe(demande, "SIRAMA");
        poster("jean@societe.mg", post("/achat/consultations/" + demande.getId() + "/choix")
                .param("proformaId", proformaSirama.toString()).param("justification", "Meilleur prix"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.EN_APPROBATION);
        assertThat(demande.getNiveauRequis()).isEqualTo(1);

        // 5. Fara (directeur IT) approuve au niveau N1 : 174 000 Ar TTC ≤ 1 000 000 Ar
        poster("fara@societe.mg", post("/approbations/" + demande.getId()).param("decision", "APPROUVEE"));
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.APPROUVEE);

        // 6. Jean crée le bon de commande : le budget est engagé
        url = poster("jean@societe.mg", post("/commandes/nouvelle/" + demande.getId())
                .param("dateLivraisonPrevue", LocalDate.now().plusDays(7).toString())
                .param("adresseLivraison", "Magasin central"));
        BonCommande commande = commandeService.trouver(idDans(url));
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.ENVOYE);
        assertThat(commande.totalTTC()).isEqualByComparingTo("174000");
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.COMMANDEE);
        assertThat(budgetService.budgetActuel(it).getMontantEngage()).isEqualByComparingTo(engageAvant.add(new BigDecimal("174000")));

        // 7. Tiana (magasinier) réceptionne les 10 câbles, tous conformes : le stock augmente
        String ligneCommande = commande.getLignes().get(0).getId().toString();
        poster("tiana@societe.mg", post("/receptions/nouvelle/" + commande.getId())
                .param("numeroBL", "BL-SIR-001")
                .param("dateLivraison", LocalDate.now().toString())
                .param("lignes[0].ligneCommandeId", ligneCommande)
                .param("lignes[0].quantiteBL", "10")
                .param("lignes[0].quantiteRecue", "10")
                .param("lignes[0].quantiteAcceptee", "10")
                .param("lignes[0].quantiteRefusee", "0")
                .param("lignes[0].quantiteQuarantaine", "0"));
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.RECEPTIONNE);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.RECEPTIONNEE);
        assertThat(stockService.disponible(cable)).isEqualTo(stockAvant + 10);

        // 8. Jean saisit la facture : conforme au BC et au BR, elle passe à payer
        url = poster("jean@societe.mg", post("/factures/nouvelle/" + commande.getId())
                .param("numero", "FA-SIR-001")
                .param("dateFacture", LocalDate.now().toString())
                .param("dateEcheance", LocalDate.now().plusDays(30).toString())
                .param("lignes[0].ligneCommandeId", ligneCommande)
                .param("lignes[0].quantite", "10")
                .param("lignes[0].prixUnitaire", "14500"));
        Facture facture = factureService.trouver(idDans(url));
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.A_PAYER);

        // 9. Hery (chef comptable) paie en deux fois : le budget est consommé
        payer(facture, "100000");
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.PARTIELLEMENT_PAYEE);
        payer(facture, "74000");
        assertThat(facture.getStatut()).isEqualTo(StatutFacture.SOLDEE);
        assertThat(budgetService.budgetActuel(it).getMontantConsomme()).isEqualByComparingTo(consommeAvant.add(new BigDecimal("174000")));

        // 10. Jean clôture : le BC est clôturé et la demande terminée
        poster("jean@societe.mg", post("/commandes/" + commande.getId() + "/cloturer"));
        assertThat(commande.getStatut()).isEqualTo(StatutCommande.CLOTURE);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.TERMINEE);
    }

    private void saisirProforma(DemandeAchat demande, String ligneDemande, String fournisseur, String prix, String delai)
            throws Exception {
        poster("jean@societe.mg", post("/achat/consultations/" + demande.getId() + "/proformas")
                .param("fournisseurId", fournisseur(fournisseur).getId().toString())
                .param("numero", "PF-" + fournisseur)
                .param("dateProforma", LocalDate.now().toString())
                .param("delaiLivraison", delai)
                .param("delaiPaiement", "30")
                .param("qualite", "4")
                .param("prix[0].ligneDemandeId", ligneDemande)
                .param("prix[0].prixUnitaire", prix));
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

    private Fournisseur fournisseur(String nom) {
        return fournisseurRepository.findAll().stream().filter(f -> f.getNom().equals(nom)).findFirst().orElseThrow();
    }

    private Long proformaDe(DemandeAchat demande, String nomFournisseur) {
        return consultationService.proformas(demande).stream()
                .filter(proforma -> proforma.getFournisseur().getNom().equals(nomFournisseur))
                .findFirst().orElseThrow().getId();
    }
}
