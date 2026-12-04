package com.manutencao.dto;

import com.manutencao.model.Manutencao;
import com.manutencao.model.Mecanico;
import com.manutencao.model.enums.Perfil;
import com.manutencao.model.enums.Prioridade;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoManutencao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Manutenção devolvida pela API, com os itens e o custo total calculado. */
public record ManutencaoResponse(
        Long id,
        Long equipamentoId,
        String equipamentoPatrimonio,
        String equipamentoModelo,
        Long solicitanteId,
        String solicitanteNome,
        Perfil solicitantePerfil,
        Long mecanicoId,
        String mecanicoNome,
        TipoManutencao tipo,
        String descricao,
        LocalDateTime dataAbertura,
        LocalDate dataPrevista,
        LocalDateTime dataConclusao,
        StatusManutencao status,
        Prioridade prioridade,
        BigDecimal custoTotal,
        List<ItemManutencaoResponse> itens) {

    public static ManutencaoResponse from(Manutencao m) {
        Mecanico mecanico = m.getMecanico();
        return new ManutencaoResponse(
                m.getId(),
                m.getEquipamento().getId(),
                m.getEquipamento().getPatrimonio(),
                m.getEquipamento().getModelo(),
                m.getSolicitante().getId(),
                m.getSolicitante().getNome(),
                m.getSolicitante().getPerfil(),
                mecanico != null ? mecanico.getId() : null,
                mecanico != null ? mecanico.getNome() : null,
                m.getTipo(),
                m.getDescricao(),
                m.getDataAbertura(),
                m.getDataPrevista(),
                m.getDataConclusao(),
                m.getStatus(),
                m.getPrioridade(),
                m.getCustoTotal(),
                m.getItens().stream().map(ItemManutencaoResponse::from).toList());
    }
}
