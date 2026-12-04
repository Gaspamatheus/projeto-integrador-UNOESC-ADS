package com.manutencao.controller;

import com.manutencao.dto.EquipamentoRequest;
import com.manutencao.dto.EquipamentoResponse;
import com.manutencao.dto.StatusEquipamentoRequest;
import com.manutencao.model.enums.StatusEquipamento;
import com.manutencao.service.EquipamentoService;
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
@RequestMapping("/equipamentos")
@Tag(name = "Equipamentos", description = "Cadastro dos maquinários agrícolas")
public class EquipamentoController {

    private final EquipamentoService service;

    public EquipamentoController(EquipamentoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os equipamentos", description = "Ordenados pelo patrimônio. Filtro opcional por status.")
    public List<EquipamentoResponse> listar(
            @Parameter(description = "Filtra pelo status") @RequestParam(required = false) StatusEquipamento status) {
        return service.listar(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um equipamento pelo id")
    public EquipamentoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra um equipamento", description = "O equipamento começa com status ATIVO.")
    @ApiResponse(responseCode = "201", description = "Equipamento cadastrado")
    public ResponseEntity<EquipamentoResponse> criar(@RequestBody @Valid EquipamentoRequest dados,
                                                     UriComponentsBuilder uriBuilder) {
        EquipamentoResponse criado = service.criar(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/equipamentos/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados cadastrais de um equipamento",
            description = "Horímetro e status não são alterados aqui: o horímetro vem dos registros de horas "
                    + "e o status tem endpoint próprio.")
    public EquipamentoResponse atualizar(@PathVariable Long id, @RequestBody @Valid EquipamentoRequest dados) {
        return service.atualizar(id, dados);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Ativa ou inativa um equipamento",
            description = "Aceita ATIVO ou INATIVO. Equipamentos EM_MANUTENCAO só mudam quando as manutenções terminam.")
    public EquipamentoResponse alterarStatus(@PathVariable Long id, @RequestBody @Valid StatusEquipamentoRequest dados) {
        return service.alterarStatus(id, dados.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um equipamento",
            description = "Só é permitido para equipamentos sem manutenções e sem registros de horas.")
    @ApiResponse(responseCode = "204", description = "Equipamento excluído")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
