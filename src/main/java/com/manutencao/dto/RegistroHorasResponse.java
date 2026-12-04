package com.manutencao.dto;

import com.manutencao.model.RegistroHorasOperacao;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Registro de horas devolvido pela API. */
public record RegistroHorasResponse(
        Long id,
        Long equipamentoId,
        String equipamentoPatrimonio,
        Long operadorId,
        String operadorNome,
        LocalDate data,
        BigDecimal horas,
        String observacao) {

    public static RegistroHorasResponse from(RegistroHorasOperacao r) {
        return new RegistroHorasResponse(r.getId(),
                r.getEquipamento().getId(), r.getEquipamento().getPatrimonio(),
                r.getOperador().getId(), r.getOperador().getNome(),
                r.getData(), r.getHoras(), r.getObservacao());
    }
}
