package com.gestionachats.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EspaceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void pageDeConnexionAccessible() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("jean@societe.mg")
    void responsableAchatRedirigeVersSonEspace() throws Exception {
        mockMvc.perform(get("/espace")).andExpect(redirectedUrl("/espace/achat"));
        mockMvc.perform(get("/espace/achat")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("paul@societe.mg")
    void utilisateurSansRoleArriveDansEspaceUtilisateur() throws Exception {
        mockMvc.perform(get("/espace")).andExpect(redirectedUrl("/espace/utilisateur"));
        mockMvc.perform(get("/espace/utilisateur")).andExpect(status().isOk());
        mockMvc.perform(get("/espace/achat")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("mamy@societe.mg")
    void directionGeneraleVoitSonEspace() throws Exception {
        mockMvc.perform(get("/espace/direction-generale")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("admin@societe.mg")
    void tousLesEspacesSAffichent() throws Exception {
        mockMvc.perform(get("/espace/admin")).andExpect(status().isOk());
    }
}
