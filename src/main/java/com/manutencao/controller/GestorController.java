package com.manutencao.controller;

import com.manutencao.dto.GestorRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.service.GestorService;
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
@RequestMapping("/gestores")
@Tag(name = "Gestores", description = "Cadastro de gestores/administradores")
public class GestorController {

    private final GestorService service;

    public GestorController(GestorService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os gestores")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um gestor pelo id")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra um gestor")
    @ApiResponse(responseCode = "201", description = "Gestor cadastrado")
    public ResponseEntity<UsuarioResponse> criar(@RequestBody @Valid GestorRequest dados, UriComponentsBuilder uriBuilder) {
        UsuarioResponse criado = service.criar(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/gestores/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um gestor", description = "Envie \"ativo\": false para desativar.")
    public UsuarioResponse atualizar(@PathVariable Long id, @RequestBody @Valid GestorRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um gestor", description = "Recusado se o gestor já abriu manutenções; nesse caso, desative-o.")
    @ApiResponse(responseCode = "204", description = "Gestor excluído")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
