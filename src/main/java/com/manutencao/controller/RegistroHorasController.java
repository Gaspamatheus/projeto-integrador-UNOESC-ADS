package com.manutencao.controller;

import com.manutencao.dto.RegistroHorasRequest;
import com.manutencao.dto.RegistroHorasResponse;
import com.manutencao.service.RegistroHorasService;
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
@RequestMapping("/registros-horas")
@Tag(name = "Registros de horas", description = "Horas de operação dos equipamentos (alimentam o horímetro)")
public class RegistroHorasController {

    private final RegistroHorasService service;

    public RegistroHorasController(RegistroHorasService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os registros de horas", description = "Mais recentes primeiro. Filtros opcionais.")
    public List<RegistroHorasResponse> listar(
            @Parameter(description = "Filtra pelo equipamento") @RequestParam(required = false) Long equipamentoId,
            @Parameter(description = "Filtra pelo operador") @RequestParam(required = false) Long operadorId) {
        return service.listar(equipamentoId, operadorId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um registro de horas pelo id")
    public RegistroHorasResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Lança horas de operação", description = "As horas são somadas ao horímetro do equipamento.")
    @ApiResponse(responseCode = "201", description = "Registro criado")
    public ResponseEntity<RegistroHorasResponse> criar(@RequestBody @Valid RegistroHorasRequest dados,
                                                       UriComponentsBuilder uriBuilder) {
        RegistroHorasResponse criado = service.criar(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/registros-horas/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Corrige um registro de horas", description = "O horímetro é ajustado pela diferença.")
    public RegistroHorasResponse atualizar(@PathVariable Long id, @RequestBody @Valid RegistroHorasRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um registro de horas", description = "As horas são descontadas do horímetro.")
    @ApiResponse(responseCode = "204", description = "Registro excluído")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
