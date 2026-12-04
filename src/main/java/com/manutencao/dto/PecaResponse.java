package com.manutencao.dto;

import com.manutencao.model.Peca;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Peça devolvida pela API, já indicando se o estoque está baixo. */
public record PecaResponse(
        Long id,
        String codigo,
        String nome,
        String fabricante,
        String unidade,
        BigDecimal estoqueMinimo,
        BigDecimal quantidadeEstoque,
        String localizacao,
        LocalDateTime ultimaAtualizacaoEstoque,
        boolean estoqueBaixo) {

    public static PecaResponse from(Peca p) {
        return new PecaResponse(p.getId(), p.getCodigo(), p.getNome(), p.getFabricante(), p.getUnidade(),
                p.getEstoqueMinimo(), p.getQuantidadeEstoque(), p.getLocalizacao(),
                p.getUltimaAtualizacaoEstoque(), p.isEstoqueBaixo());
    }
}
