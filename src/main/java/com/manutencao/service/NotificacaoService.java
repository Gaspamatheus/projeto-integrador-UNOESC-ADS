package com.manutencao.service;

import com.manutencao.dto.NotificacaoResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.model.Manutencao;
import com.manutencao.model.Notificacao;
import com.manutencao.model.Usuario;
import com.manutencao.model.enums.TipoNotificacao;
import com.manutencao.repository.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Notificações dos usuários. São criadas automaticamente pelo {@link ManutencaoService};
 * pela API o usuário apenas consulta, marca como lida e exclui.
 */
@Service
@Transactional(readOnly = true)
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    /** Cria uma notificação não lida para o usuário. */
    @Transactional
    public void notificar(Usuario destinatario, Manutencao manutencao, TipoNotificacao tipo, String mensagem) {
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(destinatario);
        notificacao.setManutencao(manutencao);
        notificacao.setTipo(tipo);
        notificacao.setMensagem(mensagem);
        notificacao.setDataEnvio(LocalDateTime.now());
        notificacao.setLida(false);
        notificacaoRepository.save(notificacao);
    }

    /** Lista as notificações, opcionalmente filtrando por usuário e/ou situação (lida/não lida). */
    public List<NotificacaoResponse> listar(Long usuarioId, Boolean lida) {
        return notificacaoRepository.buscarComFiltros(usuarioId, lida).stream()
                .map(NotificacaoResponse::from)
                .toList();
    }

    public NotificacaoResponse buscarPorId(Long id) {
        return NotificacaoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public NotificacaoResponse marcarComoLida(Long id) {
        Notificacao notificacao = buscarEntidade(id);
        notificacao.setLida(true);
        return NotificacaoResponse.from(notificacao);
    }

    @Transactional
    public void excluir(Long id) {
        notificacaoRepository.delete(buscarEntidade(id));
    }

    /** Remove as notificações de uma manutenção (usado quando a manutenção é excluída). */
    @Transactional
    public void excluirPorManutencao(Long manutencaoId) {
        notificacaoRepository.excluirPorManutencao(manutencaoId);
    }

    private Notificacao buscarEntidade(Long id) {
        return notificacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notificação", id));
    }
}
