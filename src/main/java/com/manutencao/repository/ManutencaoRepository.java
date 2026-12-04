package com.manutencao.repository;

import com.manutencao.model.Manutencao;
import com.manutencao.model.enums.StatusManutencao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {

    boolean existsByEquipamentoId(Long equipamentoId);

    boolean existsBySolicitanteId(Long usuarioId);

    boolean existsByMecanicoId(Long mecanicoId);

    /** Solicitação já recebida com este id do app (sincronização offline). */
    Optional<Manutencao> findByIdCliente(String idCliente);

    /** Verifica se o equipamento tem outra manutenção (diferente de {@code id}) em algum dos status informados. */
    boolean existsByEquipamentoIdAndStatusInAndIdNot(Long equipamentoId, Collection<StatusManutencao> status, Long id);

    /** Lista as manutenções; cada filtro é aplicado apenas quando informado (não nulo). */
    @Query("""
            select m from Manutencao m
            left join m.mecanico mec
            where (:status is null or m.status = :status)
              and (:equipamentoId is null or m.equipamento.id = :equipamentoId)
              and (:mecanicoId is null or mec.id = :mecanicoId)
            order by m.dataAbertura desc
            """)
    List<Manutencao> buscarComFiltros(@Param("status") StatusManutencao status,
                                      @Param("equipamentoId") Long equipamentoId,
                                      @Param("mecanicoId") Long mecanicoId);

    /** Manutenções abertas no intervalo [inicio, fim). Usado pelo relatório. */
    @Query("""
            select m from Manutencao m
            where m.dataAbertura >= :inicio and m.dataAbertura < :fim
            order by m.dataAbertura
            """)
    List<Manutencao> buscarAbertasNoPeriodo(@Param("inicio") LocalDateTime inicio,
                                            @Param("fim") LocalDateTime fim);
}
