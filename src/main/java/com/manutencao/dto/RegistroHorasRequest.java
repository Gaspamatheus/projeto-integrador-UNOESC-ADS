package com.manutencao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Dados para lançar ou corrigir as horas trabalhadas por um operador com um equipamento. */
public record RegistroHorasRequest(

        @Schema(example = "1")
        @NotNull(message = "O equipamento é obrigatório")
        Long equipamentoId,

        @Schema(example = "2", description = "Id de um usuário com perfil OPERADOR")
        @NotNull(message = "O operador é obrigatório")
        Long operadorId,

        @Schema(example = "2026-11-25")
        @NotNull(message = "A data é obrigatória")
        @PastOrPresent(message = "A data não pode estar no futuro")
        LocalDate data,

        @Schema(example = "8.5")
        @NotNull(message = "As horas são obrigatórias")
        @DecimalMin(value = "0.1", message = "Informe pelo menos 0.1 hora")
        @DecimalMax(value = "24.0", message = "Um registro não pode passar de 24 horas")
        BigDecimal horas,

        @Schema(example = "Gradagem do talhão 3")
        @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres")
        String observacao,

        @Schema(example = "6f1c2a0e-3b4d-4c5e-9f60-7a8b9c0d1e2f",
                description = "Opcional. UUID gerado pelo app no lançamento offline: reenviar o mesmo id "
                        + "devolve o registro já criado em vez de duplicar as horas.")
        @Size(max = 36, message = "O idCliente deve ter no máximo 36 caracteres")
        String idCliente) {
}
