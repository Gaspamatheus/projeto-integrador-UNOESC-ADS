package com.manutencao.dto;

import com.manutencao.model.enums.TipoItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Peça ou serviço lançado em uma manutenção.
 * <ul>
 *   <li>PECA: {@code pecaId} obrigatório; a quantidade é baixada do estoque. Descrição opcional (usa o nome da peça).</li>
 *   <li>SERVICO: sem {@code pecaId}; descrição obrigatória (ex.: "Mão de obra - 2h").</li>
 * </ul>
 */
public record ItemManutencaoRequest(

        @Schema(example = "PECA")
        @NotNull(message = "O tipo do item é obrigatório")
        TipoItem tipoItem,

        @Schema(example = "1", description = "Obrigatório para PECA; deve ficar vazio para SERVICO")
        Long pecaId,

        @Schema(example = "Filtro de óleo do motor")
        @Size(max = 150, message = "A descrição deve ter no máximo 150 caracteres")
        String descricao,

        @Schema(example = "1")
        @NotNull(message = "A quantidade é obrigatória")
        @DecimalMin(value = "0.01", message = "A quantidade deve ser maior que zero")
        BigDecimal quantidade,

        @Schema(example = "85.90")
        @NotNull(message = "O valor unitário é obrigatório")
        @PositiveOrZero(message = "O valor unitário não pode ser negativo")
        BigDecimal valorUnitario) {
}
