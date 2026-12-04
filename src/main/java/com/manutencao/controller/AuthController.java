package com.manutencao.controller;

import com.manutencao.dto.LoginRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login de identificação do app web: confere e-mail e senha (hash BCrypt) e devolve o usuário.
 * O app usa a resposta para saber quem está usando (perfil, menu, solicitante, notificações).
 * Não gera token: a API continua aberta, pois autenticação está fora do escopo do projeto.
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Identificação do usuário no app web")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @Operation(summary = "Confere e-mail e senha e devolve o usuário",
            description = "Usuários desativados não conseguem entrar.")
    @ApiResponse(responseCode = "200", description = "Login aceito")
    @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos, ou usuário desativado")
    public UsuarioResponse login(@RequestBody @Valid LoginRequest dados) {
        return service.autenticar(dados.email(), dados.senha());
    }
}
