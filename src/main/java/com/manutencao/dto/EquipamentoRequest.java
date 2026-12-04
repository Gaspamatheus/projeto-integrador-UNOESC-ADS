package com.manutencao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Dados para cadastrar ou atualizar um equipamento agrícola. */
public record EquipamentoRequest(

        @Schema(example = "PAT-0001")
        @NotBlank(message = "O patrimônio é obrigatório")
        @Size(max = 30, message = "O patrimônio deve ter no máximo 30 caracteres")
        String patrimonio,

        @Schema(example = "Trator")
        @NotBlank(message = "O tipo é obrigatório")
        @Size(max = 50, message = "O tipo deve ter no máximo 50 caracteres")
        String tipo,

        @Schema(example = "John Deere")
        @NotBlank(message = "A marca é obrigatória")
        @Size(max = 50, message = "A marca deve ter no máximo 50 caracteres")
        String marca,

        @Schema(example = "6110J")
        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres")
        String modelo,

        @Schema(example = "2021")
        @NotNull(message = "O ano é obrigatório")
        @Min(value = 1950, message = "O ano deve ser a partir de 1950")
        @Max(value = 2100, message = "Ano inválido")
        Integer ano,

        @Schema(description = "Leitura inicial do horímetro. Usada só no cadastro: depois o valor é "
                + "atualizado pelos registros de horas de operação.", example = "1250.0")
        @PositiveOrZero(message = "O horímetro não pode ser negativo")
        BigDecimal horimetro) {
}
