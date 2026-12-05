package com.gestionachats.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gestionachats.dto.DemandeForm;
import com.gestionachats.dto.DemandeForm.LigneForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Decision;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Produit;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.repository.UtilisateurRepository;
import java.math.BigDecimal;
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
}
