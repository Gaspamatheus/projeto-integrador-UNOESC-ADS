package com.manutencao.dto;

import com.manutencao.model.enums.Prioridade;
import com.manutencao.model.enums.TipoManutencao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Dados para abrir uma manutenção. Status, data de abertura e custo total
 * são definidos pelo sistema e por isso não fazem parte da requisição.
 */
public record ManutencaoRequest(

        @Schema(example = "1")
        @NotNull(message = "O equipamento é obrigatório")
        Long equipamentoId,

        @Schema(example = "1", description = "Id do usuário (de qualquer perfil) que está abrindo a manutenção")
        @NotNull(message = "O solicitante é obrigatório")
        Long solicitanteId,

        @Schema(example = "4", description = "Opcional na abertura. Obrigatório para iniciar a manutenção.")
        Long mecanicoId,

        @Schema(example = "PREVENTIVA")
        @NotNull(message = "O tipo é obrigatório")
        TipoManutencao tipo,

        @Schema(example = "Revisão de 1250 horas: troca de óleo e filtros")
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 5000, message = "A descrição deve ter no máximo 5000 caracteres")
        String descricao,

        @Schema(example = "2026-12-05")
        @FutureOrPresent(message = "A data prevista não pode estar no passado")
        LocalDate dataPrevista,

        @Schema(example = "MEDIA")
        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade,

        @Schema(example = "0b7e4d2c-1a3f-4e5d-8c9b-6a7f8e9d0c1b",
                description = "Opcional. UUID gerado pelo app na solicitação offline: reenviar o mesmo id "
                        + "devolve a manutenção já aberta em vez de abrir outra.")
        @Size(max = 36, message = "O idCliente deve ter no máximo 36 caracteres")
        String idCliente) {
}
