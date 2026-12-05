package com.gestionachats.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ReferentielControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithUserDetails("admin@societe.mg")
    void adminVoitToutesLesPagesDeParametrage() throws Exception {
        for (String url : new String[]{"/admin/utilisateurs", "/admin/utilisateurs?id=1", "/admin/directions",
                "/parametres", "/fournisseurs", "/fournisseurs?id=1", "/produits", "/produits?id=1", "/budgets", "/audit", "/audit?document=DA"}) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    @WithUserDetails("hery@societe.mg")
    void chefComptableVoitLesBudgetsMaisNePeutPasLesModifier() throws Exception {
        mockMvc.perform(get("/budgets")).andExpect(status().isOk());
        mockMvc.perform(get("/finance/validations")).andExpect(status().isOk());
        mockMvc.perform(post("/budgets").with(csrf())
                        .param("directionId", "1").param("annee", "2026").param("montantAlloue", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("jean@societe.mg")
    void responsableAchatGereLesFournisseurs() throws Exception {
        for (String url : new String[]{"/achat/demandes", "/stock", "/stock/mouvements"}) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
        mockMvc.perform(post("/fournisseurs").with(csrf())
                        .param("code", "F-099").param("nom", "TEST").param("email", "t@t.mg"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/admin/utilisateurs")).andExpect(status().isForbidden());
    }
}
