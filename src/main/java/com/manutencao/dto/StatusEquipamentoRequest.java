package com.manutencao.dto;

import com.manutencao.model.enums.StatusEquipamento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Ativa ou inativa um equipamento. EM_MANUTENCAO é definido apenas pelo sistema. */
public record StatusEquipamentoRequest(

        @Schema(example = "INATIVO", allowableValues = {"ATIVO", "INATIVO"})
        @NotNull(message = "O status é obrigatório")
        StatusEquipamento status) {
}
