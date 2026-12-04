package com.manutencao.service;

import com.manutencao.dto.RelatorioManutencaoResponse;
import com.manutencao.dto.RelatorioManutencaoResponse.ResumoEquipamento;
import com.manutencao.dto.RelatorioManutencaoResponse.ResumoManutencao;
import com.manutencao.exception.DadosInvalidosException;
import com.manutencao.model.EquipamentoAgricola;
import com.manutencao.model.Manutencao;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoManutencao;
import com.manutencao.repository.ManutencaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Relatório de manutenções por período, calculado a partir dos dados já gravados
 * (não há tabela de relatório: o resultado está sempre atualizado).
 */
@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final ManutencaoRepository manutencaoRepository;

    public RelatorioService(ManutencaoRepository manutencaoRepository) {
        this.manutencaoRepository = manutencaoRepository;
    }

    /** Considera as manutenções abertas entre {@code inicio} e {@code fim} (datas inclusivas). */
    public RelatorioManutencaoResponse gerarRelatorioManutencoes(LocalDate inicio, LocalDate fim) {
        if (fim.isBefore(inicio)) {
            throw new DadosInvalidosException("A data final deve ser igual ou posterior à data inicial");
        }
        List<Manutencao> manutencoes = manutencaoRepository.buscarAbertasNoPeriodo(
                inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());

        // contagens começam em zero para todos os valores, assim o JSON sempre traz todas as chaves
        Map<StatusManutencao, Long> porStatus = new EnumMap<>(StatusManutencao.class);
        Arrays.stream(StatusManutencao.values()).forEach(s -> porStatus.put(s, 0L));
        Map<TipoManutencao, Long> porTipo = new EnumMap<>(TipoManutencao.class);
        Arrays.stream(TipoManutencao.values()).forEach(t -> porTipo.put(t, 0L));

        BigDecimal custoTotal = BigDecimal.ZERO;
        for (Manutencao m : manutencoes) {
            porStatus.merge(m.getStatus(), 1L, Long::sum);
            porTipo.merge(m.getTipo(), 1L, Long::sum);
            custoTotal = custoTotal.add(custoConsiderado(m));
        }

        return new RelatorioManutencaoResponse(
                inicio,
                fim,
                LocalDateTime.now(),
                manutencoes.size(),
                custoTotal.setScale(2, RoundingMode.HALF_UP),
                porStatus,
                porTipo,
                resumirPorEquipamento(manutencoes),
                manutencoes.stream().map(this::resumir).toList());
    }

    /** Agrupa por equipamento e ordena do maior para o menor custo. */
    private List<ResumoEquipamento> resumirPorEquipamento(List<Manutencao> manutencoes) {
        Map<Long, List<Manutencao>> porEquipamento = manutencoes.stream()
                .collect(Collectors.groupingBy(m -> m.getEquipamento().getId(), LinkedHashMap::new, Collectors.toList()));

        return porEquipamento.values().stream()
                .map(lista -> {
                    EquipamentoAgricola equipamento = lista.get(0).getEquipamento();
                    BigDecimal custo = lista.stream()
                            .map(this::custoConsiderado)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new ResumoEquipamento(equipamento.getId(), equipamento.getPatrimonio(),
                            equipamento.getModelo(), lista.size(), custo);
                })
                .sorted(Comparator.comparing(ResumoEquipamento::custoTotal).reversed())
                .toList();
    }

    private ResumoManutencao resumir(Manutencao m) {
        return new ResumoManutencao(m.getId(), m.getEquipamento().getPatrimonio(), m.getTipo(), m.getStatus(),
                m.getPrioridade(), m.getDataAbertura(), m.getDataConclusao(), m.getCustoTotal());
    }

    /** Manutenções canceladas não geram custo (as peças voltaram ao estoque). */
    private BigDecimal custoConsiderado(Manutencao m) {
        return m.getStatus() == StatusManutencao.CANCELADA ? BigDecimal.ZERO : m.getCustoTotal();
    }
}
