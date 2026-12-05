package com.gestionachats.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.repository.DemandeAchatRepository;
import com.gestionachats.repository.ProduitRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DemandeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DemandeAchatRepository demandeRepository;

    @Autowired
    private ProduitRepository produitRepository;

    @Test
    @WithUserDetails("paul@societe.mg")
    void unUtilisateurCreeEtSoumetUneDemande() throws Exception {
        Long produitId = produitRepository.findAll().get(0).getId();

        mockMvc.perform(get("/demandes/nouvelle")).andExpect(status().isOk());
        mockMvc.perform(post("/demandes").with(csrf())
                        .param("type", "HORS_MATIERE")
                        .param("justification", "Sauvegardes")
                        .param("lignes[0].produitId", produitId.toString())
                        .param("lignes[0].quantite", "10")
                        .param("lignes[0].prixEstime", "25000")
                        .param("soumettre", "true"))
                .andExpect(status().is3xxRedirection());

        List<DemandeAchat> demandes = demandeRepository.findAll();
        DemandeAchat demande = demandes.get(demandes.size() - 1);
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.SOUMISE);
        assertThat(demande.getDirection().getCode()).isEqualTo("IT");
        assertThat(demande.montantEstime()).isEqualByComparingTo("250000");

        mockMvc.perform(get("/demandes/" + demande.getId())).andExpect(status().isOk());
        mockMvc.perform(get("/demandes")).andExpect(status().isOk());
        mockMvc.perform(get("/demandes?vue=direction")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("paul@societe.mg")
    void seuleLaDirectionAchatsDemandeDesMatieresPremieres() throws Exception {
        Long produitId = produitRepository.findAll().get(0).getId();
        mockMvc.perform(post("/demandes").with(csrf())
                        .header("Referer", "/demandes/nouvelle")
                        .param("type", "MATIERE_PREMIERE")
                        .param("justification", "Test")
                        .param("lignes[0].produitId", produitId.toString())
                        .param("lignes[0].quantite", "1"))
                .andExpect(flash().attributeExists("erreur"));
    }

    @Test
    @WithUserDetails("paul@societe.mg")
    void unUtilisateurSansRoleNeVoitPasToutesLesDemandes() throws Exception {
        mockMvc.perform(get("/demandes?vue=toutes").header("Referer", "/demandes"))
                .andExpect(flash().attributeExists("erreur"));
    }
}
