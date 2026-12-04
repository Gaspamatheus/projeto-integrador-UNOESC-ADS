package com.manutencao.dto;

import com.manutencao.model.enums.Prioridade;
import com.manutencao.model.enums.TipoManutencao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Campos editáveis de uma manutenção em aberto. Equipamento e solicitante não mudam depois
 * da abertura; o status muda pelo endpoint PATCH /manutencoes/{id}/status.
 */
public record ManutencaoAtualizacaoRequest(

        @Schema(example = "4", description = "Mecânico responsável. Não pode ficar vazio com a manutenção EM_ANDAMENTO.")
        Long mecanicoId,

        @Schema(example = "PREVENTIVA")
        @NotNull(message = "O tipo é obrigatório")
        TipoManutencao tipo,

        @Schema(example = "Revisão de 1250 horas: troca de óleo, filtros e correia do alternador")
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 5000, message = "A descrição deve ter no máximo 5000 caracteres")
        String descricao,

        @Schema(example = "2026-12-08")
        LocalDate dataPrevista,

        @Schema(example = "ALTA")
        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade) {
}
