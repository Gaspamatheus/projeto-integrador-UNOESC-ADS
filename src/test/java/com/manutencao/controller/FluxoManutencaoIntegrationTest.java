package com.manutencao.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração do fluxo principal do sistema, de ponta a ponta pela API:
 * cadastros → abertura da manutenção → itens (estoque e custo) → mudança de status →
 * notificações → relatório. Roda em uma transação desfeita ao final.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxoManutencaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fluxoCompletoDeUmaManutencao() throws Exception {
        // --- Cadastros ---
        long gestorId = criar("/api/gestores", """
                {"nome": "Gestor Teste", "email": "gestor@teste.com", "senha": "segredo1"}""");
        long mecanicoId = criar("/api/mecanicos", """
                {"nome": "Mecânico Teste", "email": "mecanico@teste.com", "senha": "segredo1",
                 "especialidade": "Hidráulica", "registroProfissional": "MEC-T-01"}""");
        long equipamentoId = criar("/api/equipamentos", """
                {"patrimonio": "PAT-T-01", "tipo": "Colheitadeira", "marca": "New Holland",
                 "modelo": "CR 8.90", "ano": 2021, "horimetro": 2000}""");
        long pecaId = criar("/api/pecas", """
                {"codigo": "MANG-01", "nome": "Mangueira hidráulica", "unidade": "UN",
                 "estoqueMinimo": 2, "quantidadeEstoque": 10}""");

        // a senha nunca aparece na resposta
        mockMvc.perform(get("/api/usuarios/{id}", gestorId))
                .andExpect(jsonPath("$.perfil").value("GESTOR"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        // --- Abertura: equipamento vai para EM_MANUTENCAO ---
        long manutencaoId = criar("/api/manutencoes", """
                {"equipamentoId": %d, "solicitanteId": %d, "mecanicoId": %d, "tipo": "CORRETIVA",
                 "descricao": "Vazamento no cilindro do molinete", "prioridade": "ALTA"}"""
                .formatted(equipamentoId, gestorId, mecanicoId));
        mockMvc.perform(get("/api/equipamentos/{id}", equipamentoId))
                .andExpect(jsonPath("$.status").value("EM_MANUTENCAO"));

        // --- Itens: peça baixa o estoque, serviço não; custo total é recalculado ---
        criar("/api/manutencoes/" + manutencaoId + "/itens", """
                {"tipoItem": "PECA", "pecaId": %d, "quantidade": 3, "valorUnitario": 50.00}""".formatted(pecaId));
        criar("/api/manutencoes/" + manutencaoId + "/itens", """
                {"tipoItem": "SERVICO", "descricao": "Mão de obra", "quantidade": 2, "valorUnitario": 100.00}""");

        mockMvc.perform(get("/api/pecas/{id}", pecaId))
                .andExpect(jsonPath("$.quantidadeEstoque").value(7.0));
        mockMvc.perform(get("/api/manutencoes/{id}", manutencaoId))
                .andExpect(jsonPath("$.custoTotal").value(350.0))
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.itens[0].descricao").value("Mangueira hidráulica"));

        // sem saldo suficiente: 409 e o estoque não muda
        enviarJson(post("/api/manutencoes/{id}/itens", manutencaoId), """
                {"tipoItem": "PECA", "pecaId": %d, "quantidade": 50, "valorUnitario": 50.00}""".formatted(pecaId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(containsString("Estoque insuficiente")));

        // --- Status: não pula etapas ---
        alterarStatus(manutencaoId, "CONCLUIDA").andExpect(status().isConflict());
        alterarStatus(manutencaoId, "EM_ANDAMENTO").andExpect(status().isOk());
        alterarStatus(manutencaoId, "CONCLUIDA")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.dataConclusao").isNotEmpty());

        // equipamento liberado
        mockMvc.perform(get("/api/equipamentos/{id}", equipamentoId))
                .andExpect(jsonPath("$.status").value("ATIVO"));

        // --- Notificações automáticas ---
        mockMvc.perform(get("/api/notificacoes").param("usuarioId", String.valueOf(mecanicoId)))
                .andExpect(jsonPath("$[0].tipo").value("MANUTENCAO_ATRIBUIDA"));
        mockMvc.perform(get("/api/notificacoes").param("usuarioId", String.valueOf(gestorId)))
                .andExpect(jsonPath("$[0].tipo").value("MANUTENCAO_CONCLUIDA"))
                .andExpect(jsonPath("$[0].lida").value(false));

        // --- Concluída não pode mais ser alterada nem excluída ---
        enviarJson(post("/api/manutencoes/{id}/itens", manutencaoId), """
                {"tipoItem": "SERVICO", "descricao": "Extra", "quantidade": 1, "valorUnitario": 10}""")
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/manutencoes/{id}", manutencaoId)).andExpect(status().isConflict());

        // equipamento e peça com histórico não podem ser excluídos
        mockMvc.perform(delete("/api/equipamentos/{id}", equipamentoId)).andExpect(status().isConflict());
        mockMvc.perform(delete("/api/pecas/{id}", pecaId)).andExpect(status().isConflict());

        // --- Relatório do período ---
        mockMvc.perform(get("/api/relatorios/manutencoes").param("inicio", "2000-01-01").param("fim", "2100-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadePorStatus.CONCLUIDA").value(1))
                .andExpect(jsonPath("$.porEquipamento[0].patrimonio").value("PAT-T-01"))
                .andExpect(jsonPath("$.porEquipamento[0].custoTotal").value(350.0));
    }

    @Test
    void cancelarDevolveAsPecasEExcluirLiberaOEquipamento() throws Exception {
        long gestorId = criar("/api/gestores", """
                {"nome": "Gestor Dois", "email": "gestor2@teste.com", "senha": "segredo1"}""");
        long equipamentoId = criar("/api/equipamentos", """
                {"patrimonio": "PAT-T-02", "tipo": "Trator", "marca": "Valtra", "modelo": "A950", "ano": 2020}""");
        long pecaId = criar("/api/pecas", """
                {"codigo": "FLT-T-02", "nome": "Filtro", "unidade": "UN", "estoqueMinimo": 1, "quantidadeEstoque": 5}""");
        long manutencaoId = criar("/api/manutencoes", """
                {"equipamentoId": %d, "solicitanteId": %d, "tipo": "PREVENTIVA",
                 "descricao": "Troca de filtro", "prioridade": "BAIXA"}""".formatted(equipamentoId, gestorId));
        criar("/api/manutencoes/" + manutencaoId + "/itens", """
                {"tipoItem": "PECA", "pecaId": %d, "quantidade": 2, "valorUnitario": 40}""".formatted(pecaId));

        // sem mecânico não dá para iniciar
        alterarStatus(manutencaoId, "EM_ANDAMENTO")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(containsString("mecânico")));

        // cancelar devolve as 2 unidades ao estoque
        alterarStatus(manutencaoId, "CANCELADA").andExpect(status().isOk());
        mockMvc.perform(get("/api/pecas/{id}", pecaId)).andExpect(jsonPath("$.quantidadeEstoque").value(5.0));
        mockMvc.perform(get("/api/equipamentos/{id}", equipamentoId)).andExpect(jsonPath("$.status").value("ATIVO"));

        // cancelada pode ser excluída
        mockMvc.perform(delete("/api/manutencoes/{id}", manutencaoId)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/manutencoes/{id}", manutencaoId)).andExpect(status().isNotFound());
    }

    /** Faz um POST com o JSON, exige 201 e devolve o id criado. */
    private long criar(String url, String json) throws Exception {
        String resposta = enviarJson(post(url), json)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(resposta, "$.id");
        return id.longValue();
    }

    private ResultActions alterarStatus(long manutencaoId, String novoStatus) throws Exception {
        return enviarJson(patch("/api/manutencoes/{id}/status", manutencaoId), "{\"status\": \"" + novoStatus + "\"}");
    }

    private ResultActions enviarJson(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder requisicao,
                                     String json) throws Exception {
        return mockMvc.perform(requisicao.contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
