package com.manutencao.controller;

import com.manutencao.dto.UsuarioResponse;
import com.manutencao.model.enums.Perfil;
import com.manutencao.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Consulta geral de usuários. O cadastro é feito pelos endpoints de cada perfil. */
@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários", description = "Consulta de todos os usuários. Cadastro em /gestores, /operadores e /mecanicos.")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todos os usuários", description = "Filtro opcional por perfil.")
    public List<UsuarioResponse> listar(
            @Parameter(description = "Filtra pelo perfil") @RequestParam(required = false) Perfil perfil) {
        return service.listar(perfil);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um usuário de qualquer perfil pelo id")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }
}
