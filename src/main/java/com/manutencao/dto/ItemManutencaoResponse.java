package com.manutencao.dto;

import com.manutencao.model.ItemManutencao;
import com.manutencao.model.Peca;
import com.manutencao.model.enums.TipoItem;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Item de manutenção devolvido pela API, com o valor total da linha. */
public record ItemManutencaoResponse(
        Long id,
        TipoItem tipoItem,
        Long pecaId,
        String pecaCodigo,
        String descricao,
        BigDecimal quantidade,
        BigDecimal valorUnitario,
        BigDecimal valorTotal) {

    public static ItemManutencaoResponse from(ItemManutencao i) {
        Peca peca = i.getPeca();
        return new ItemManutencaoResponse(i.getId(), i.getTipoItem(),
                peca != null ? peca.getId() : null,
                peca != null ? peca.getCodigo() : null,
                i.getDescricao(), i.getQuantidade(), i.getValorUnitario(),
                i.getValorTotal().setScale(2, RoundingMode.HALF_UP));
    }
}
