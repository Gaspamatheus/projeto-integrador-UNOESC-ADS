package com.manutencao.controller;

import com.manutencao.dto.ItemManutencaoRequest;
import com.manutencao.dto.ItemManutencaoResponse;
import com.manutencao.service.ItemManutencaoService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/manutencoes/{manutencaoId}/itens")
@Tag(name = "Itens da manutenção", description = "Peças e serviços de uma manutenção (atualizam estoque e custo total)")
public class ItemManutencaoController {

    private final ItemManutencaoService service;

    public ItemManutencaoController(ItemManutencaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os itens de uma manutenção")
    public List<ItemManutencaoResponse> listar(@PathVariable Long manutencaoId) {
        return service.listar(manutencaoId);
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "Busca um item da manutenção")
    public ItemManutencaoResponse buscar(@PathVariable Long manutencaoId, @PathVariable Long itemId) {
        return service.buscarPorId(manutencaoId, itemId);
    }

    @PostMapping
    @Operation(summary = "Adiciona uma peça ou serviço",
            description = "PECA: informe pecaId; a quantidade sai do estoque (409 se não houver saldo). "
                    + "SERVICO: informe a descrição, sem pecaId. O custo total da manutenção é recalculado.")
    @ApiResponse(responseCode = "201", description = "Item adicionado")
    public ResponseEntity<ItemManutencaoResponse> adicionar(@PathVariable Long manutencaoId,
                                                            @RequestBody @Valid ItemManutencaoRequest dados,
                                                            UriComponentsBuilder uriBuilder) {
        ItemManutencaoResponse criado = service.adicionar(manutencaoId, dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/manutencoes/{manutencaoId}/itens/{itemId}")
                .buildAndExpand(manutencaoId, criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Atualiza um item", description = "O estoque é ajustado pela diferença e o custo total recalculado.")
    public ItemManutencaoResponse atualizar(@PathVariable Long manutencaoId, @PathVariable Long itemId,
                                            @RequestBody @Valid ItemManutencaoRequest dados) {
        return service.atualizar(manutencaoId, itemId, dados);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove um item", description = "Peças voltam ao estoque e o custo total é recalculado.")
    @ApiResponse(responseCode = "204", description = "Item removido")
    public void remover(@PathVariable Long manutencaoId, @PathVariable Long itemId) {
        service.remover(manutencaoId, itemId);
    }
}
