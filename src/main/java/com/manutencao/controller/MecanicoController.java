package com.manutencao.controller;

import com.manutencao.dto.MecanicoRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.service.MecanicoService;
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
@RequestMapping("/mecanicos")
@Tag(name = "Mecânicos", description = "Cadastro dos mecânicos")
public class MecanicoController {

    private final MecanicoService service;

    public MecanicoController(MecanicoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os mecânicos")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um mecânico pelo id")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra um mecânico")
    @ApiResponse(responseCode = "201", description = "Mecânico cadastrado")
    public ResponseEntity<UsuarioResponse> criar(@RequestBody @Valid MecanicoRequest dados, UriComponentsBuilder uriBuilder) {
        UsuarioResponse criado = service.criar(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/mecanicos/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um mecânico", description = "Envie \"ativo\": false para desativar.")
    public UsuarioResponse atualizar(@PathVariable Long id, @RequestBody @Valid MecanicoRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um mecânico",
            description = "Recusado se o mecânico já foi responsável por manutenções; nesse caso, desative-o.")
    @ApiResponse(responseCode = "204", description = "Mecânico excluído")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
