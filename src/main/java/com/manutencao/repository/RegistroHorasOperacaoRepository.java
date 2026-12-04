package com.manutencao.repository;

import com.manutencao.model.RegistroHorasOperacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RegistroHorasOperacaoRepository extends JpaRepository<RegistroHorasOperacao, Long> {

    boolean existsByEquipamentoId(Long equipamentoId);

    boolean existsByOperadorId(Long operadorId);

    /** Lançamento já recebido com este id do app (sincronização offline). */
    Optional<RegistroHorasOperacao> findByIdCliente(String idCliente);

    /** Lista os registros; cada filtro é aplicado apenas quando informado (não nulo). */
    @Query("""
            select r from RegistroHorasOperacao r
            where (:equipamentoId is null or r.equipamento.id = :equipamentoId)
              and (:operadorId is null or r.operador.id = :operadorId)
            order by r.data desc, r.id desc
            """)
    List<RegistroHorasOperacao> buscarComFiltros(@Param("equipamentoId") Long equipamentoId,
                                                 @Param("operadorId") Long operadorId);
}
