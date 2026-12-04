package com.manutencao.dto;

import com.manutencao.model.enums.StatusManutencao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Novo status da manutenção. Transições: ABERTA → EM_ANDAMENTO → CONCLUIDA, ou → CANCELADA. */
public record StatusManutencaoRequest(

        @Schema(example = "EM_ANDAMENTO")
        @NotNull(message = "O status é obrigatório")
        StatusManutencao status) {
}
