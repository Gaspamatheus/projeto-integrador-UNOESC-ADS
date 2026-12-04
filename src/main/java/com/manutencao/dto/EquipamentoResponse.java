package com.manutencao.dto;

import com.manutencao.model.EquipamentoAgricola;
import com.manutencao.model.enums.StatusEquipamento;

import java.math.BigDecimal;

/** Equipamento agrícola devolvido pela API. */
public record EquipamentoResponse(
        Long id,
        String patrimonio,
        String tipo,
        String marca,
        String modelo,
        Integer ano,
        BigDecimal horimetro,
        StatusEquipamento status) {

    public static EquipamentoResponse from(EquipamentoAgricola e) {
        return new EquipamentoResponse(e.getId(), e.getPatrimonio(), e.getTipo(), e.getMarca(),
                e.getModelo(), e.getAno(), e.getHorimetro(), e.getStatus());
    }
}
