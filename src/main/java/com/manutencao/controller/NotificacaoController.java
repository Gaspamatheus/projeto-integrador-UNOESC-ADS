package com.manutencao.controller;

import com.manutencao.dto.NotificacaoResponse;
import com.manutencao.service.NotificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Notificações são geradas pelo sistema; aqui o usuário consulta, marca como lida e exclui. */
@RestController
@RequestMapping("/notificacoes")
@Tag(name = "Notificações", description = "Avisos gerados automaticamente pelas manutenções")
public class NotificacaoController {

    private final NotificacaoService service;

    public NotificacaoController(NotificacaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista as notificações", description = "Mais recentes primeiro. Filtros opcionais.")
    public List<NotificacaoResponse> listar(
            @Parameter(description = "Filtra pelo destinatário") @RequestParam(required = false) Long usuarioId,
            @Parameter(description = "true = só lidas, false = só não lidas") @RequestParam(required = false) Boolean lida) {
        return service.listar(usuarioId, lida);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma notificação pelo id")
    public NotificacaoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PatchMapping("/{id}/lida")
    @Operation(summary = "Marca uma notificação como lida")
    public NotificacaoResponse marcarComoLida(@PathVariable Long id) {
        return service.marcarComoLida(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma notificação")
    @ApiResponse(responseCode = "204", description = "Notificação excluída")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
