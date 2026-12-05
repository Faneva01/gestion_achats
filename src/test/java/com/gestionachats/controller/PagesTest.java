package com.gestionachats.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gestionachats.Scenario;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Facture;
import com.gestionachats.model.Reception;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Scenario scenario;

    @Autowired
    private UserDetailsService utilisateurs;

    private void afficher(String... urls) throws Exception {
        for (String url : urls) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    @WithUserDetails("jean@societe.mg")
    void pagesDuResponsableAchat() throws Exception {
        DemandeAchat soumise = scenario.demandeSoumise("paul@societe.mg", "P-001", 10, "25000");
        DemandeAchat consultation = scenario.demandeAvecTroisProformas("P-005", 2, "900000");
        DemandeAchat approbation = scenario.demandeEnApprobation("P-003", 50, "30000");
        DemandeAchat approuvee = scenario.demandeApprouvee("P-002", 5, "15000");
        BonCommande commande = scenario.commande("P-001", 10, "25000");

        afficher("/achat/demandes", "/achat/consultations",
                "/achat/consultations/" + consultation.getId(),
                "/achat/consultations/" + consultation.getId() + "/comparaison",
                "/achat/consultations/" + consultation.getId() + "/comparaison?criteres=QUALITE&criteres=PRIX",
                "/demandes/" + soumise.getId(), "/demandes/" + consultation.getId(), "/demandes/" + approbation.getId(),
                "/demandes?vue=toutes", "/commandes", "/commandes/nouvelle/" + approuvee.getId(),
                "/commandes/" + commande.getId(), "/demandes/" + commande.getDemande().getId());
    }

    @Test
    @WithUserDetails("lalao@societe.mg")
    void pagesDeLaFinance() throws Exception {
        scenario.demandeSoumise("paul@societe.mg", "P-001", 10, "25000");
        scenario.demandeSoumise("paul@societe.mg", "P-004", 10, "800");
        afficher("/finance/validations", "/budgets", "/parametres", "/espace/finance");
    }

    @Test
    @WithUserDetails("mamy@societe.mg")
    void pagesDeLaDirectionGenerale() throws Exception {
        scenario.demandeEnApprobation("MP-001", 5000, "3500");
        scenario.demandeEnApprobation("P-005", 2, "900000");
        afficher("/approbations", "/espace/direction-generale", "/audit", "/budgets");
    }

    @Test
    @WithUserDetails("fara@societe.mg")
    void pagesDuDirecteurIT() throws Exception {
        scenario.demandeEnApprobation("P-005", 2, "900000");
        afficher("/approbations", "/espace/direction", "/demandes?vue=direction");
    }

    @Test
    @WithUserDetails("tiana@societe.mg")
    void pagesDuMagasinier() throws Exception {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        Reception reception = scenario.receptionner(commande, "BL-1", 5, 2, 3);
        afficher("/receptions", "/receptions/nouvelle/" + commande.getId(), "/receptions/" + reception.getId(),
                "/stock/quarantaine", "/stock", "/stock/mouvements", "/commandes", "/commandes/" + commande.getId(),
                "/espace/magasin");
    }

    @Test
    @WithUserDetails("jean@societe.mg")
    void reclamationPrereplieEtEnregistree() throws Exception {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 8, 2, 0);
        String url = "/reclamations/nouvelle/" + commande.getId() + "/" + commande.getLignes().get(0).getId();

        mockMvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("nous constatons que 2 unit")));
        mockMvc.perform(post(url).with(csrf()).param("destinataire", "contact@sirama.mg")
                        .param("objet", "Réclamation").param("motif", "Défectueux").param("quantite", "2")
                        .param("message", "Bonjour"))
                .andExpect(status().is3xxRedirection());
        afficher("/reclamations", "/commandes/" + commande.getId());
    }

    @Test
    @WithUserDetails("hery@societe.mg")
    void pagesDeFacturation() throws Exception {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 8, 2, 0);
        Facture bloquee = scenario.facturer(commande, "FA-1", 10, "15000");
        BonCommande autre = scenario.commande("P-003", 50, "30000");
        scenario.receptionner(autre, "BL-2", 50, 0, 0);
        Facture aPayer = scenario.facturer(autre, "FA-2", 50, "30000");
        mockMvc.perform(post("/factures/" + aPayer.getId() + "/paiement").with(csrf())
                        .param("montant", "500000").param("mode", "Virement"))
                .andExpect(status().is3xxRedirection());
        afficher("/factures", "/factures/" + bloquee.getId(), "/factures/" + aPayer.getId(), "/espace/finance");
    }

    @Test
    @WithUserDetails("jean@societe.mg")
    void saisieDeFacture() throws Exception {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 10, 0, 0);
        afficher("/factures", "/factures/nouvelle/" + commande.getId());
    }

    @Test
    void tableauxDeBordAvecDonnees() throws Exception {
        BonCommande commande = scenario.commande("P-002", 10, "15000");
        scenario.receptionner(commande, "BL-1", 6, 1, 3);
        scenario.facturer(commande, "FA-1", 7, "15000");
        scenario.demandeEnApprobation("P-005", 2, "900000");
        scenario.demandeSoumise("paul@societe.mg", "P-001", 10, "25000");

        String[][] espaces = {
                {"paul@societe.mg", "/espace/utilisateur"}, {"fara@societe.mg", "/espace/direction"},
                {"lalao@societe.mg", "/espace/finance"}, {"hery@societe.mg", "/espace/finance"},
                {"jean@societe.mg", "/espace/achat"}, {"tiana@societe.mg", "/espace/magasin"},
                {"mamy@societe.mg", "/espace/direction-generale"}, {"admin@societe.mg", "/espace/admin"}};
        for (String[] espace : espaces) {
            mockMvc.perform(get(espace[1]).with(user(utilisateurs.loadUserByUsername(espace[0]))))
                    .andExpect(status().isOk());
        }
    }
}
