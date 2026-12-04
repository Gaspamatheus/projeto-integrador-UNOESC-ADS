package com.manutencao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** E-mail e senha para entrar no app. */
public record LoginRequest(

        @Schema(example = "carla.mendes@fazenda.com")
        @NotBlank(message = "Informe o e-mail")
        String email,

        @Schema(example = "gestor123")
        @NotBlank(message = "Informe a senha")
        String senha) {
}
