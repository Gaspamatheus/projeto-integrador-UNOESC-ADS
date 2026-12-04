package com.manutencao.controller;

import com.manutencao.dto.PecaRequest;
import com.manutencao.dto.PecaResponse;
import com.manutencao.service.PecaService;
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
@RequestMapping("/pecas")
@Tag(name = "Peças", description = "Cadastro de peças e controle de estoque")
public class PecaController {

    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista as peças", description = "Ordenadas pelo nome.")
    public List<PecaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/estoque-baixo")
    @Operation(summary = "Lista as peças que precisam de reposição",
            description = "Peças com quantidade em estoque igual ou abaixo do estoque mínimo.")
    public List<PecaResponse> listarEstoqueBaixo() {
        return service.listarEstoqueBaixo();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma peça pelo id")
    public PecaResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra uma peça")
    @ApiResponse(responseCode = "201", description = "Peça cadastrada")
    public ResponseEntity<PecaResponse> criar(@RequestBody @Valid PecaRequest dados, UriComponentsBuilder uriBuilder) {
        PecaResponse criada = service.criar(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/pecas/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma peça",
            description = "Alterar quantidadeEstoque aqui funciona como ajuste de inventário (entrada de compra, contagem).")
    public PecaResponse atualizar(@PathVariable Long id, @RequestBody @Valid PecaRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma peça", description = "Só é permitido para peças nunca usadas em manutenções.")
    @ApiResponse(responseCode = "204", description = "Peça excluída")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
