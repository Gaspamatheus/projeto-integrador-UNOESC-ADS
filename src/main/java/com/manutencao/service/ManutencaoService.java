package com.manutencao.service;

import com.manutencao.dto.ManutencaoAtualizacaoRequest;
import com.manutencao.dto.ManutencaoRequest;
import com.manutencao.dto.ManutencaoResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.EquipamentoAgricola;
import com.manutencao.model.ItemManutencao;
import com.manutencao.model.Manutencao;
import com.manutencao.model.Mecanico;
import com.manutencao.model.Usuario;
import com.manutencao.model.enums.StatusEquipamento;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoItem;
import com.manutencao.model.enums.TipoNotificacao;
import com.manutencao.repository.ManutencaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Regras do ciclo de vida de uma manutenção.
 * <ul>
 *   <li>Abrir: status ABERTA, data de abertura automática, equipamento vai para EM_MANUTENCAO.</li>
 *   <li>Iniciar (EM_ANDAMENTO): exige mecânico responsável.</li>
 *   <li>Concluir: registra a data de conclusão e notifica o solicitante.</li>
 *   <li>Cancelar: devolve as peças ao estoque e notifica o solicitante.</li>
 *   <li>Ao concluir ou cancelar, o equipamento volta a ATIVO se não tiver outra manutenção em aberto.</li>
 *   <li>Designar um mecânico gera uma notificação para ele.</li>
 * </ul>
 * Os itens (peças e serviços) são tratados em {@link ItemManutencaoService}.
 */
@Service
@Transactional(readOnly = true)
public class ManutencaoService {

    /** Status em que a manutenção ainda "ocupa" o equipamento. */
    private static final List<StatusManutencao> STATUS_EM_ABERTO =
            List.of(StatusManutencao.ABERTA, StatusManutencao.EM_ANDAMENTO);

    private final ManutencaoRepository manutencaoRepository;
    private final EquipamentoService equipamentoService;
    private final UsuarioService usuarioService;
    private final MecanicoService mecanicoService;
    private final NotificacaoService notificacaoService;

    public ManutencaoService(ManutencaoRepository manutencaoRepository,
                             EquipamentoService equipamentoService,
                             UsuarioService usuarioService,
                             MecanicoService mecanicoService,
                             NotificacaoService notificacaoService) {
        this.manutencaoRepository = manutencaoRepository;
        this.equipamentoService = equipamentoService;
        this.usuarioService = usuarioService;
        this.mecanicoService = mecanicoService;
        this.notificacaoService = notificacaoService;
    }

    /** Lista as manutenções (mais recentes primeiro), com filtros opcionais. */
    public List<ManutencaoResponse> listar(StatusManutencao status, Long equipamentoId, Long mecanicoId) {
        return manutencaoRepository.buscarComFiltros(status, equipamentoId, mecanicoId).stream()
                .map(ManutencaoResponse::from)
                .toList();
    }

    public ManutencaoResponse buscarPorId(Long id) {
        return ManutencaoResponse.from(buscarEntidade(id));
    }

    public Manutencao buscarEntidade(Long id) {
        return manutencaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Manutenção", id));
    }

    /**
     * Abre a manutenção. Se o app reenviar uma solicitação que já chegou (mesmo {@code idCliente}),
     * devolve a manutenção existente em vez de abrir outra.
     */
    @Transactional
    public ManutencaoResponse abrir(ManutencaoRequest dados) {
        String idCliente = Textos.limparOuNulo(dados.idCliente());
        if (idCliente != null) {
            Optional<Manutencao> existente = manutencaoRepository.findByIdCliente(idCliente);
            if (existente.isPresent()) {
                return ManutencaoResponse.from(existente.get());
            }
        }
        EquipamentoAgricola equipamento = equipamentoService.buscarEntidade(dados.equipamentoId());
        if (equipamento.getStatus() == StatusEquipamento.INATIVO) {
            throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                    + " está inativo e não pode receber manutenção");
        }
        Usuario solicitante = usuarioService.buscarAtivo(dados.solicitanteId());
        Mecanico mecanico = dados.mecanicoId() == null ? null : mecanicoService.buscarAtivo(dados.mecanicoId());

        Manutencao manutencao = new Manutencao();
        manutencao.setEquipamento(equipamento);
        manutencao.setSolicitante(solicitante);
        manutencao.setMecanico(mecanico);
        manutencao.setTipo(dados.tipo());
        manutencao.setDescricao(dados.descricao().trim());
        manutencao.setDataPrevista(dados.dataPrevista());
        manutencao.setPrioridade(dados.prioridade());
        manutencao.setStatus(StatusManutencao.ABERTA);
        manutencao.setDataAbertura(LocalDateTime.now());
        manutencao.setCustoTotal(BigDecimal.ZERO);
        manutencao.setIdCliente(idCliente);

        equipamento.setStatus(StatusEquipamento.EM_MANUTENCAO);
        Manutencao salva = manutencaoRepository.save(manutencao);

        if (mecanico != null) {
            notificarMecanicoDesignado(salva);
        }
        return ManutencaoResponse.from(salva);
    }

    /** Edita os dados de uma manutenção que ainda não foi concluída nem cancelada. */
    @Transactional
    public ManutencaoResponse atualizar(Long id, ManutencaoAtualizacaoRequest dados) {
        Manutencao manutencao = buscarEntidade(id);
        garantirNaoFinalizada(manutencao);

        Mecanico novoMecanico = dados.mecanicoId() == null ? null : mecanicoService.buscarAtivo(dados.mecanicoId());
        if (novoMecanico == null && manutencao.getStatus() == StatusManutencao.EM_ANDAMENTO) {
            throw new RegraNegocioException("Uma manutenção em andamento precisa ter um mecânico responsável");
        }
        Long mecanicoAnteriorId = manutencao.getMecanico() != null ? manutencao.getMecanico().getId() : null;
        boolean mecanicoMudou = novoMecanico != null && !Objects.equals(mecanicoAnteriorId, novoMecanico.getId());

        manutencao.setMecanico(novoMecanico);
        manutencao.setTipo(dados.tipo());
        manutencao.setDescricao(dados.descricao().trim());
        manutencao.setDataPrevista(dados.dataPrevista());
        manutencao.setPrioridade(dados.prioridade());

        if (mecanicoMudou) {
            notificarMecanicoDesignado(manutencao);
        }
        return ManutencaoResponse.from(manutencao);
    }

    /** Muda o status seguindo o fluxo ABERTA → EM_ANDAMENTO → CONCLUIDA (ou → CANCELADA). */
    @Transactional
    public ManutencaoResponse alterarStatus(Long id, StatusManutencao novoStatus) {
        Manutencao manutencao = buscarEntidade(id);
        StatusManutencao atual = manutencao.getStatus();
        if (!atual.podeMudarPara(novoStatus)) {
            throw new RegraNegocioException("Não é possível mudar a manutenção de " + atual + " para " + novoStatus);
        }

        if (novoStatus == StatusManutencao.EM_ANDAMENTO && manutencao.getMecanico() == null) {
            throw new RegraNegocioException("Designe um mecânico responsável antes de iniciar a manutenção");
        }
        if (novoStatus == StatusManutencao.CONCLUIDA) {
            manutencao.setDataConclusao(LocalDateTime.now());
        }
        if (novoStatus == StatusManutencao.CANCELADA) {
            devolverPecasAoEstoque(manutencao);
        }
        manutencao.setStatus(novoStatus);

        if (novoStatus.isFinalizado()) {
            liberarEquipamentoSeNaoHouverOutraManutencao(manutencao);
            notificarSolicitante(manutencao);
        }
        return ManutencaoResponse.from(manutencao);
    }

    /**
     * Exclui uma manutenção ABERTA (devolvendo as peças ao estoque) ou CANCELADA.
     * Em andamento ela deve ser cancelada antes; concluída faz parte do histórico do equipamento.
     */
    @Transactional
    public void excluir(Long id) {
        Manutencao manutencao = buscarEntidade(id);
        StatusManutencao status = manutencao.getStatus();
        if (status == StatusManutencao.EM_ANDAMENTO || status == StatusManutencao.CONCLUIDA) {
            throw new RegraNegocioException("Só é possível excluir manutenções ABERTAS ou CANCELADAS. "
                    + "Esta está " + status + (status == StatusManutencao.EM_ANDAMENTO
                    ? ": cancele-a antes de excluir." : " e faz parte do histórico do equipamento."));
        }
        if (status == StatusManutencao.ABERTA) {
            devolverPecasAoEstoque(manutencao);
            liberarEquipamentoSeNaoHouverOutraManutencao(manutencao);
        }
        notificacaoService.excluirPorManutencao(id);
        manutencaoRepository.delete(manutencao);
    }

    /** Garante que a manutenção ainda pode ser editada (não está CONCLUIDA nem CANCELADA). */
    public void garantirNaoFinalizada(Manutencao manutencao) {
        if (manutencao.isFinalizada()) {
            throw new RegraNegocioException("A manutenção " + manutencao.getId() + " está "
                    + manutencao.getStatus() + " e não pode mais ser alterada");
        }
    }

    private void devolverPecasAoEstoque(Manutencao manutencao) {
        for (ItemManutencao item : manutencao.getItens()) {
            if (item.getTipoItem() == TipoItem.PECA) {
                item.getPeca().devolverEstoque(item.getQuantidade());
            }
        }
    }

    private void liberarEquipamentoSeNaoHouverOutraManutencao(Manutencao manutencao) {
        EquipamentoAgricola equipamento = manutencao.getEquipamento();
        boolean temOutraEmAberto = manutencaoRepository.existsByEquipamentoIdAndStatusInAndIdNot(
                equipamento.getId(), STATUS_EM_ABERTO, manutencao.getId());
        if (!temOutraEmAberto && equipamento.getStatus() == StatusEquipamento.EM_MANUTENCAO) {
            equipamento.setStatus(StatusEquipamento.ATIVO);
        }
    }

    private void notificarMecanicoDesignado(Manutencao manutencao) {
        String mensagem = String.format("Você foi designado(a) para a manutenção %s nº %d do equipamento %s.",
                manutencao.getTipo().name().toLowerCase(), manutencao.getId(),
                manutencao.getEquipamento().getPatrimonio());
        notificacaoService.notificar(manutencao.getMecanico(), manutencao,
                TipoNotificacao.MANUTENCAO_ATRIBUIDA, mensagem);
    }

    private void notificarSolicitante(Manutencao manutencao) {
        String patrimonio = manutencao.getEquipamento().getPatrimonio();
        if (manutencao.getStatus() == StatusManutencao.CONCLUIDA) {
            String mensagem = String.format("A manutenção nº %d do equipamento %s foi concluída. Custo total: %s.",
                    manutencao.getId(), patrimonio, formatarMoeda(manutencao.getCustoTotal()));
            notificacaoService.notificar(manutencao.getSolicitante(), manutencao,
                    TipoNotificacao.MANUTENCAO_CONCLUIDA, mensagem);
        } else {
            String mensagem = String.format("A manutenção nº %d do equipamento %s foi cancelada.",
                    manutencao.getId(), patrimonio);
            notificacaoService.notificar(manutencao.getSolicitante(), manutencao,
                    TipoNotificacao.MANUTENCAO_CANCELADA, mensagem);
        }
    }

    /** Formata em reais (R$ 1.234,56). NumberFormat não é thread-safe, por isso uma instância por chamada. */
    private static String formatarMoeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }
}
