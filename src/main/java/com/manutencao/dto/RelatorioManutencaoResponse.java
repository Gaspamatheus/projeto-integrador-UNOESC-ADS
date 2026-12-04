package com.manutencao.dto;

import com.manutencao.model.enums.Prioridade;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoManutencao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Relatório das manutenções abertas em um período. É calculado na hora a partir da tabela
 * manutencao (substitui as antigas tabelas RELATORIO_MANUTENCAO e RELATORIO_MANUTENCAO_ITEM).
 *
 * @param custoTotal soma do custo das manutenções do período, sem contar as canceladas
 */
public record RelatorioManutencaoResponse(
        LocalDate periodoInicial,
        LocalDate periodoFinal,
        LocalDateTime dataGeracao,
        long totalManutencoes,
        BigDecimal custoTotal,
        Map<StatusManutencao, Long> quantidadePorStatus,
        Map<TipoManutencao, Long> quantidadePorTipo,
        List<ResumoEquipamento> porEquipamento,
        List<ResumoManutencao> manutencoes) {

    /** Totais de um equipamento no período (custo sem as canceladas). */
    public record ResumoEquipamento(
            Long equipamentoId,
            String patrimonio,
            String modelo,
            long quantidadeManutencoes,
            BigDecimal custoTotal) {
    }

    /** Linha do relatório: uma manutenção do período. */
    public record ResumoManutencao(
            Long id,
            String equipamentoPatrimonio,
            TipoManutencao tipo,
            StatusManutencao status,
            Prioridade prioridade,
            LocalDateTime dataAbertura,
            LocalDateTime dataConclusao,
            BigDecimal custoTotal) {
    }
}
