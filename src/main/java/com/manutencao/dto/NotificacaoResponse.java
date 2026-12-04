package com.manutencao.dto;

import com.manutencao.model.Notificacao;
import com.manutencao.model.enums.TipoNotificacao;

import java.time.LocalDateTime;

/** Notificação devolvida pela API. */
public record NotificacaoResponse(
        Long id,
        Long usuarioId,
        String usuarioNome,
        Long manutencaoId,
        TipoNotificacao tipo,
        String mensagem,
        LocalDateTime dataEnvio,
        boolean lida) {

    public static NotificacaoResponse from(Notificacao n) {
        return new NotificacaoResponse(n.getId(), n.getUsuario().getId(), n.getUsuario().getNome(),
                n.getManutencao().getId(), n.getTipo(), n.getMensagem(), n.getDataEnvio(), n.isLida());
    }
}
