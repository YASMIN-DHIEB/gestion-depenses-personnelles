package com.gestiondepenses;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;

    private int createUser() throws Exception {
        MvcResult result = mvc.perform(post("/api/utilisateurs").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isCreated()).andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("idUtilisateur").asInt();
    }

    @Test
    void creeEtPersisteUtilisateur() throws Exception {
        int id = createUser();
        mvc.perform(get("/api/utilisateurs/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.idUtilisateur").value(id));
        mvc.perform(get("/api/utilisateurs")).andExpect(status().isOk()).andExpect(jsonPath("$[0].idUtilisateur").value(id));
    }

    @Test
    void creeRevenuEtDepenseAssociesEtLesRelit() throws Exception {
        int userId = createUser();
        MvcResult categoryResult = mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Logement\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nom").value("Logement")).andReturn();
        int categoryId = objectMapper.readTree(categoryResult.getResponse().getContentAsString()).get("idCategorie").asInt();
        String income = "{\"montant\":1250.00,\"date\":\"2026-11-27\",\"description\":\"Salaire\",\"utilisateurId\":" + userId + "}";
        MvcResult incomeResult = mvc.perform(post("/api/revenus").contentType(MediaType.APPLICATION_JSON).content(income))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.type").value("REVENU")).andReturn();
        int incomeId = objectMapper.readTree(incomeResult.getResponse().getContentAsString()).get("idOperation").asInt();
        mvc.perform(get("/api/revenus/{id}", incomeId)).andExpect(status().isOk()).andExpect(jsonPath("$.montant").value(1250.0));
        String expense = "{\"montant\":500.25,\"date\":\"2026-11-27\",\"description\":\"Loyer\",\"utilisateurId\":" + userId + ",\"categorieId\":" + categoryId + "}";
        MvcResult expenseResult = mvc.perform(post("/api/depenses").contentType(MediaType.APPLICATION_JSON).content(expense))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.type").value("DEPENSE"))
                .andExpect(jsonPath("$.categorieNom").value("Logement")).andReturn();
        int expenseId = objectMapper.readTree(expenseResult.getResponse().getContentAsString()).get("idOperation").asInt();
        mvc.perform(get("/api/depenses/{id}", expenseId)).andExpect(status().isOk()).andExpect(jsonPath("$.categorieId").value(categoryId));
    }

    @Test
    void refuseMontantInvalideDateManquanteUtilisateurAbsentEtCategorieSansNom() throws Exception {
        int userId = createUser();
        String invalidAmount = "{\"montant\":0,\"date\":\"2026-11-27\",\"description\":\"Test\",\"utilisateurId\":" + userId + "}";
        mvc.perform(post("/api/revenus").contentType(MediaType.APPLICATION_JSON).content(invalidAmount)).andExpect(status().isBadRequest());
        String missingDate = "{\"montant\":10,\"description\":\"Test\",\"utilisateurId\":" + userId + "}";
        mvc.perform(post("/api/revenus").contentType(MediaType.APPLICATION_JSON).content(missingDate)).andExpect(status().isBadRequest());
        String unknownUser = "{\"montant\":10,\"date\":\"2026-11-27\",\"description\":\"Test\",\"utilisateurId\":999999}";
        mvc.perform(post("/api/revenus").contentType(MediaType.APPLICATION_JSON).content(unknownUser)).andExpect(status().isNotFound());
        mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\" \"}"))
                .andExpect(status().isBadRequest());
    }
}
