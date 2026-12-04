package com.manutencao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Dados para cadastrar ou atualizar uma peça e seu estoque. */
public record PecaRequest(

        @Schema(example = "FLT-OL-001")
        @NotBlank(message = "O código é obrigatório")
        @Size(max = 30, message = "O código deve ter no máximo 30 caracteres")
        String codigo,

        @Schema(example = "Filtro de óleo do motor")
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,

        @Schema(example = "Fleetguard")
        @Size(max = 80, message = "O fabricante deve ter no máximo 80 caracteres")
        String fabricante,

        @Schema(example = "UN", description = "Unidade de medida: UN, L, KG, M...")
        @NotBlank(message = "A unidade é obrigatória")
        @Size(max = 10, message = "A unidade deve ter no máximo 10 caracteres")
        String unidade,

        @Schema(example = "5")
        @NotNull(message = "O estoque mínimo é obrigatório")
        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        BigDecimal estoqueMinimo,

        @Schema(example = "20", description = "Saldo atual. Ao editar, funciona como ajuste de inventário.")
        @NotNull(message = "A quantidade em estoque é obrigatória")
        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        BigDecimal quantidadeEstoque,

        @Schema(example = "Almoxarifado A - prateleira 2")
        @Size(max = 80, message = "A localização deve ter no máximo 80 caracteres")
        String localizacao) {
}
