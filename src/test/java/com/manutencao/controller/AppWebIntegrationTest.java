package com.manutencao.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração dos recursos usados pelo app web: login de identificação,
 * reenvio de lançamentos feitos offline (idCliente) e encaminhamento das telas para o index.html.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AppWebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginComSenhaCorretaDevolveUsuarioSemSenha() throws Exception {
        criar("/api/mecanicos", """
                {"nome": "Mecânico Login", "email": "mec.login@teste.com", "senha": "segredo1",
                 "especialidade": "Hidráulica", "registroProfissional": "MEC-LOGIN-1"}""");

        enviarJson(post("/api/auth/login"), """
                {"email": "  MEC.LOGIN@teste.com ", "senha": "segredo1"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mecânico Login"))
                .andExpect(jsonPath("$.perfil").value("MECANICO"))
                .andExpect(jsonPath("$.especialidade").value("Hidráulica"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void loginComSenhaErradaOuEmailInexistenteDevolve401() throws Exception {
        criar("/api/gestores", """
                {"nome": "Gestor Login", "email": "gestor.login@teste.com", "senha": "segredo1"}""");

        enviarJson(post("/api/auth/login"), """
                {"email": "gestor.login@teste.com", "senha": "errada"}""")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos"));
        enviarJson(post("/api/auth/login"), """
                {"email": "ninguem@teste.com", "senha": "segredo1"}""")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos"));
        enviarJson(post("/api/auth/login"), """
                {"email": "", "senha": ""}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos", hasSize(2)));
    }

    @Test
    void usuarioDesativadoNaoConsegueEntrar() throws Exception {
        criar("/api/gestores", """
                {"nome": "Gestor Inativo", "email": "inativo@teste.com", "senha": "segredo1", "ativo": false}""");

        enviarJson(post("/api/auth/login"), """
                {"email": "inativo@teste.com", "senha": "segredo1"}""")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Usuário desativado. Procure o gestor."));
    }

    @Test
    void edicaoSemSenhaMantemASenhaAtualMasCadastroExigeSenha() throws Exception {
        long id = criar("/api/operadores", """
                {"nome": "Operador Edição", "email": "op.edicao@teste.com", "senha": "segredo1", "matricula": "OP-ED-1"}""");

        enviarJson(put("/api/operadores/{id}", id), """
                {"nome": "Operador Editado", "email": "op.edicao@teste.com", "matricula": "OP-ED-1"}""")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Operador Editado"));
        enviarJson(post("/api/auth/login"), """
                {"email": "op.edicao@teste.com", "senha": "segredo1"}""")
                .andExpect(status().isOk());

        enviarJson(post("/api/gestores"), """
                {"nome": "Sem Senha", "email": "sem.senha@teste.com"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("A senha é obrigatória no cadastro"));
    }

    @Test
    void reenviarLancamentoDeHorasComMesmoIdClienteNaoDuplica() throws Exception {
        long operadorId = criar("/api/operadores", """
                {"nome": "Operador Offline", "email": "op.offline@teste.com", "senha": "segredo1", "matricula": "OP-OFF-1"}""");
        long equipamentoId = criar("/api/equipamentos", """
                {"patrimonio": "PAT-OFF-1", "tipo": "Trator", "marca": "Valtra", "modelo": "A950",
                 "ano": 2022, "horimetro": 100.0}""");
        String corpo = """
                {"equipamentoId": %d, "operadorId": %d, "data": "%s", "horas": 7.5, "idCliente": "%s"}"""
                .formatted(equipamentoId, operadorId, LocalDate.now(), UUID.randomUUID());

        long primeiro = idDe(enviarJson(post("/api/registros-horas"), corpo).andExpect(status().isCreated()));
        long reenviado = idDe(enviarJson(post("/api/registros-horas"), corpo).andExpect(status().isCreated()));

        assertThat(reenviado).isEqualTo(primeiro);
        mockMvc.perform(get("/api/registros-horas").param("equipamentoId", String.valueOf(equipamentoId)))
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/equipamentos/{id}", equipamentoId))
                .andExpect(jsonPath("$.horimetro").value(107.5));
    }

    @Test
    void reenviarSolicitacaoDeManutencaoComMesmoIdClienteNaoAbreOutra() throws Exception {
        long operadorId = criar("/api/operadores", """
                {"nome": "Operador Pedido", "email": "op.pedido@teste.com", "senha": "segredo1", "matricula": "OP-OFF-2"}""");
        long equipamentoId = criar("/api/equipamentos", """
                {"patrimonio": "PAT-OFF-2", "tipo": "Plantadeira", "marca": "Stara", "modelo": "Princesa",
                 "ano": 2020, "horimetro": 0}""");
        String corpo = """
                {"equipamentoId": %d, "solicitanteId": %d, "tipo": "CORRETIVA",
                 "descricao": "Disco de corte travando", "prioridade": "ALTA", "idCliente": "%s"}"""
                .formatted(equipamentoId, operadorId, UUID.randomUUID());

        long primeira = idDe(enviarJson(post("/api/manutencoes"), corpo).andExpect(status().isCreated()));
        long reenviada = idDe(enviarJson(post("/api/manutencoes"), corpo).andExpect(status().isCreated()));

        assertThat(reenviada).isEqualTo(primeira);
        mockMvc.perform(get("/api/manutencoes").param("equipamentoId", String.valueOf(equipamentoId)))
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void telasDoAppSaoEncaminhadasParaOIndexEApiContinuaRespondendoJson() throws Exception {
        mockMvc.perform(get("/")).andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/manutencoes")).andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/manutencoes/3")).andExpect(forwardedUrl("/index.html"));
        mockMvc.perform(get("/pessoas/operadores/novo")).andExpect(forwardedUrl("/index.html"));

        mockMvc.perform(get("/api/equipamentos"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        mockMvc.perform(get("/api/nao-existe")).andExpect(status().isNotFound());
    }

    /** Faz um POST com o JSON, exige 201 e devolve o id criado. */
    private long criar(String url, String json) throws Exception {
        return idDe(enviarJson(post(url), json).andExpect(status().isCreated()));
    }

    private long idDe(ResultActions resultado) throws Exception {
        Number id = JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private ResultActions enviarJson(MockHttpServletRequestBuilder requisicao, String json) throws Exception {
        return mockMvc.perform(requisicao.contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
