package com.manutencao.controller;

import com.manutencao.dto.OperadorRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.service.OperadorService;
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
@RequestMapping("/operadores")
@Tag(name = "Operadores", description = "Cadastro dos operadores de máquinas")
public class OperadorController {

    private final OperadorService service;

    public OperadorController(OperadorService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista os operadores")
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um operador pelo id")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra um operador")
    @ApiResponse(responseCode = "201", description = "Operador cadastrado")
    public ResponseEntity<UsuarioResponse> criar(@RequestBody @Valid OperadorRequest dados, UriComponentsBuilder uriBuilder) {
        UsuarioResponse criado = service.criar(dados);
        URI location = uriBuilder.path(WebConfig.PREFIXO_API + "/operadores/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um operador", description = "Envie \"ativo\": false para desativar.")
    public UsuarioResponse atualizar(@PathVariable Long id, @RequestBody @Valid OperadorRequest dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um operador",
            description = "Recusado se o operador já lançou horas ou abriu manutenções; nesse caso, desative-o.")
    @ApiResponse(responseCode = "204", description = "Operador excluído")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
