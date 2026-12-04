package com.manutencao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dados para cadastrar ou atualizar um gestor/administrador. */
public record GestorRequest(

        @Schema(example = "Carla Mendes")
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @Schema(example = "carla.mendes@fazenda.com")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @Schema(example = "senha123", description = "Gravada como hash BCrypt; nunca é devolvida pela API. "
                + "Obrigatória no cadastro. Na edição, envie null (ou omita) para manter a senha atual.")
        @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
        String senha,

        @Schema(example = "true", description = "Opcional. No cadastro, o padrão é true; na edição, mantém o valor atual.")
        Boolean ativo) {
}
