package com.manutencao.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste de integração do CRUD de equipamentos: requisições HTTP reais (MockMvc) passando por
 * controller, service, repositório e banco (H2). Cada teste roda em uma transação desfeita ao final.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EquipamentoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void executaCrudCompleto() throws Exception {
        // CREATE
        MvcResult criado = mockMvc.perform(post("/api/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patrimonio": "pat-9001", "tipo": "Trator", "marca": "Massey Ferguson",
                                 "modelo": "MF 4707", "ano": 2023, "horimetro": 15.5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/equipamentos/")))
                .andExpect(jsonPath("$.patrimonio").value("PAT-9001"))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.horimetro").value(15.5))
                .andReturn();
        long id = idDe(criado);

        // READ (por id e na listagem)
        mockMvc.perform(get("/api/equipamentos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("MF 4707"));
        mockMvc.perform(get("/api/equipamentos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].patrimonio", hasItem("PAT-9001")));

        // UPDATE
        mockMvc.perform(put("/api/equipamentos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patrimonio": "PAT-9001", "tipo": "Trator", "marca": "Massey Ferguson",
                                 "modelo": "MF 4709", "ano": 2023}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("MF 4709"))
                .andExpect(jsonPath("$.horimetro").value(15.5)); // horímetro não muda na edição

        // DELETE
        mockMvc.perform(delete("/api/equipamentos/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/equipamentos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(containsString("não encontrado")));
    }

    @Test
    void retorna400ComOsCamposInvalidos() throws Exception {
        mockMvc.perform(post("/api/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patrimonio": "", "tipo": "Trator", "marca": "Valtra", "modelo": "A950", "ano": 1800}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[*].campo", hasItem("patrimonio")))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("ano")));
    }

    @Test
    void retorna409ParaPatrimonioDuplicado() throws Exception {
        String corpo = """
                {"patrimonio": "PAT-9002", "tipo": "Pulverizador", "marca": "Jacto", "modelo": "Uniport", "ano": 2022}
                """;
        mockMvc.perform(post("/api/equipamentos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/equipamentos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(containsString("PAT-9002")));
    }

    @Test
    void naoAceitaDefinirEmManutencaoManualmente() throws Exception {
        long id = idDe(mockMvc.perform(post("/api/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patrimonio": "PAT-9003", "tipo": "Plantadeira", "marca": "Stara", "modelo": "Princesa", "ano": 2019}
                                """))
                .andReturn());

        mockMvc.perform(patch("/api/equipamentos/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"EM_MANUTENCAO\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/equipamentos/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    private static long idDe(MvcResult resultado) throws Exception {
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
