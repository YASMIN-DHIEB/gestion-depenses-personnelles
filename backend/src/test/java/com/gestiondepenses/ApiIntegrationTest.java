package com.gestiondepenses;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;

    private MockHttpSession compteConnecte() throws Exception {
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);
        String registration = "{\"nomUtilisateur\":\"" + username + "\",\"motDePasse\":\"motdepasse123\"}";
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isOk());

        MvcResult result = mvc.perform(post("/api/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isOk()).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private int createCategory(MockHttpSession session, String name) throws Exception {
        MvcResult result = mvc.perform(post("/api/categories").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"" + name + "\"}"))
                .andExpect(status().isCreated()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("idCategorie").asInt();
    }

    @Test
    void inscriptionConnexionEtRoutesPrivees() throws Exception {
        mvc.perform(get("/api/revenus")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"inconnu\",\"motDePasse\":\"motdepasse123\"}"))
                .andExpect(status().isUnauthorized());
        MockHttpSession session = compteConnecte();
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomUtilisateur").isNotEmpty())
                .andExpect(jsonPath("$.idUtilisateur").isNumber());
    }

    @Test
    void operationsEtCategoriesSontIsoleesEtModifiables() throws Exception {
        MockHttpSession proprietaire = compteConnecte();
        MockHttpSession autreCompte = compteConnecte();
        String categoryName = "Logement-" + UUID.randomUUID();
        int categoryId = createCategory(proprietaire, categoryName);
        mvc.perform(post("/api/categories").session(proprietaire).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"" + categoryName.toLowerCase() + "\"}"))
                .andExpect(status().isConflict());
        String expense = "{\"montant\":500.25,\"date\":\"2026-11-27\",\"description\":\"Loyer\",\"categorieId\":"
                + categoryId + "}";
        MvcResult result = mvc.perform(post("/api/depenses").session(proprietaire).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(expense))
                .andExpect(status().isCreated()).andReturn();
        int expenseId = objectMapper.readTree(result.getResponse().getContentAsString()).get("idOperation").asInt();

        mvc.perform(get("/api/depenses").session(autreCompte))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/api/depenses/{id}", expenseId).session(autreCompte))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/categories/{id}", categoryId).session(autreCompte))
                .andExpect(status().isNotFound());

        mvc.perform(put("/api/categories/{id}", categoryId).session(proprietaire).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Logement révisé\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Logement révisé"));
        mvc.perform(put("/api/depenses/{id}", expenseId).session(proprietaire).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montant\":650,\"date\":\"2026-11-28\",\"description\":\"Loyer révisé\",\"categorieId\":"
                                + categoryId + "}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.montant").value(650));
        mvc.perform(delete("/api/categories/{id}", categoryId).session(proprietaire).with(csrf()))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/depenses/{id}", expenseId).session(proprietaire).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/depenses/{id}", expenseId).session(proprietaire))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/categories/{id}", categoryId).session(proprietaire).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void budgetsEtRapportsMensuelsSontPersistesParProfil() throws Exception {
        MockHttpSession session = compteConnecte();
        int categoryId = createCategory(session, "Transport-" + UUID.randomUUID());
        mvc.perform(post("/api/revenus").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montant\":1250,\"date\":\"2026-11-02\",\"description\":\"Salaire\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/depenses").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montant\":200,\"date\":\"2026-11-03\",\"description\":\"Bus\",\"categorieId\":"
                                + categoryId + "}"))
                .andExpect(status().isCreated());

        String budget = "{\"mois\":11,\"annee\":2026,\"montantLimite\":300,\"categorieId\":" + categoryId + "}";
        mvc.perform(post("/api/budgets").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(budget))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.montantLimite").value(300));
        mvc.perform(post("/api/budgets").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(budget))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/budgets?annee=2026&mois=11").session(session))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].categorieId").value(categoryId));
        MockHttpSession otherAccount = compteConnecte();
        mvc.perform(get("/api/budgets?annee=2026&mois=11").session(otherAccount))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());

        mvc.perform(put("/api/rapports/mensuels/2026/11").session(session).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRevenus").value(1250))
                .andExpect(jsonPath("$.totalDepenses").value(200))
                .andExpect(jsonPath("$.solde").value(1050));
        mvc.perform(put("/api/rapports/mensuels/2026/11").session(otherAccount).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRevenus").value(0))
                .andExpect(jsonPath("$.totalDepenses").value(0));
    }

    @Test
    void refuseLesDonneesInvalidesEtLesCategoriesEtrangères() throws Exception {
        MockHttpSession session = compteConnecte();
        String invalidAmount = "{\"montant\":0,\"date\":\"2026-11-27\",\"description\":\"Test\"}";
        mvc.perform(post("/api/revenus").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(invalidAmount))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/categories").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\" \"}"))
                .andExpect(status().isBadRequest());
    }
}
