package com.manutencao.repository;

import com.manutencao.model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    /** Lista as notificações, mais recentes primeiro; cada filtro é aplicado apenas quando informado. */
    @Query("""
            select n from Notificacao n
            where (:usuarioId is null or n.usuario.id = :usuarioId)
              and (:lida is null or n.lida = :lida)
            order by n.dataEnvio desc, n.id desc
            """)
    List<Notificacao> buscarComFiltros(@Param("usuarioId") Long usuarioId, @Param("lida") Boolean lida);

    @Modifying
    @Query("delete from Notificacao n where n.usuario.id = :usuarioId")
    void excluirPorUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query("delete from Notificacao n where n.manutencao.id = :manutencaoId")
    void excluirPorManutencao(@Param("manutencaoId") Long manutencaoId);
}
