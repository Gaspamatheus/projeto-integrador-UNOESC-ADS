package com.manutencao.controller;

import com.manutencao.dto.ManutencaoAtualizacaoRequest;
import com.manutencao.dto.ManutencaoRequest;
import com.manutencao.dto.ManutencaoResponse;
import com.manutencao.dto.StatusManutencaoRequest;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.service.ManutencaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.manutencao.config.WebConfig;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/manutencoes")
@Tag(name = "Manutenções", description = "Abertura, acompanhamento e encerramento das manutenções")
public class ManutencaoController {

    private final ManutencaoService service;

    public ManutencaoController(ManutencaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista as manutenções", description = "Mais recentes primeiro. Filtros opcionais.")
    public List<ManutencaoResponse> listar(
            @Parameter(description = "Filtra pelo status") @RequestParam(required = false) StatusManutencao status,
            @Parameter(description = "Filtra pelo equipamento") @RequestParam(required = false) Long equipamentoId,
            @Parameter(description = "Filtra pelo mecânico responsável") @RequestParam(required = false) Long mecanicoId) {
        return service.listar(status, equipamentoId, mecanicoId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma manutenção pelo id, com seus itens")
    public ManutencaoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Abre uma manutenção",
            description = "Começa como ABERTA, com data de abertura atual e custo zero. O equipamento passa para "
                    + "EM_MANUTENCAO. Se um mecânico for informado, ele recebe uma notificação.")
    @ApiResponse(responseCode = "201", description = "Manutenção aberta")
    public ResponseEntity<ManutencaoResponse> abrir(@RequestBody @Valid ManutencaoRequest dados,
                                                    UriComponentsBuilder uriBuilder) {
        ManutencaoResponse criada = service.abrir(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/manutencoes/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma manutenção em aberto",
            description = "Permite trocar mecânico, tipo, descrição, data prevista e prioridade. "
                    + "Manutenções concluídas ou canceladas não podem ser alteradas.")
    public ManutencaoResponse atualizar(@PathVariable Long id, @RequestBody @Valid ManutencaoAtualizacaoRequest dados) {
        return service.atualizar(id, dados);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Muda o status da manutenção",
            description = "Fluxo: ABERTA → EM_ANDAMENTO (exige mecânico) → CONCLUIDA; ABERTA ou EM_ANDAMENTO → CANCELADA "
                    + "(devolve as peças ao estoque). Ao concluir ou cancelar, o solicitante é notificado e o "
                    + "equipamento volta a ATIVO se não houver outra manutenção em aberto.")
    public ManutencaoResponse alterarStatus(@PathVariable Long id, @RequestBody @Valid StatusManutencaoRequest dados) {
        return service.alterarStatus(id, dados.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma manutenção",
            description = "Só para manutenções ABERTAS (as peças voltam ao estoque) ou CANCELADAS.")
    @ApiResponse(responseCode = "204", description = "Manutenção excluída")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
